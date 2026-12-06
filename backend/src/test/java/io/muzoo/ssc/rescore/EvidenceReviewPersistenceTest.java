package io.muzoo.ssc.rescore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.domain.EvidenceDisposition;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.FindingEvidenceRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.repository.ReviewQueueRepository;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.FindingEvidenceService;
import io.muzoo.ssc.rescore.service.ReviewQueueService;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class EvidenceReviewPersistenceTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;
    private String schema;
    private TrustedScope scope;
    private ImportRepository imports;
    private UUID first;
    private UUID second;
    private UUID actor;
    private String token;
    private SessionRegistry sessions;
    private TenantGuard guard;

    @BeforeEach
    void prepareDisposableDatabase() throws Exception {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci", System.getenv("SPRING_DATASOURCE_URL"));

        schema = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        Flyway migration = Flyway.configure()
                .dataSource(dataSource).schemas(schema).defaultSchema(schema).createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10").load();
        assertEquals(5, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);

        scope = addScope();
        imports = new ImportRepository(dataSource, schema);
        Path fixture = Path.of("fixtures", "research-multilog.json");
        byte[] original = Files.readAllBytes(Files.exists(fixture) ? fixture : Path.of("..").resolve(fixture));
        var staged = new LegacyResearchParser().stage(original);
        imports.record(scope, staged);
        assertEquals(2, staged.logs().size());
        first = staged.logs().get(0).sourceLogId();
        second = staged.logs().get(1).sourceLogId();

        actor = UUID.randomUUID();
        sessions = new SessionRegistry(Clock.systemUTC(), Duration.ofMinutes(5));
        token = sessions.issue(new SessionRegistry.Identity(actor, scope.organizationId())).token();
        guard = new TenantGuard(sessions, ignored -> principal(Role.AUDITOR));
    }

    private TrustedScope addScope() {
        var value = new TrustedScope(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "synthetic");
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", value.organizationId());
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", value.organizationId(), value.clientId());
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)",
                value.organizationId(), value.clientId(), value.engagementId());
        return value;
    }

    private Principal principal(Role role) {
        return new Principal(scope.organizationId(), role, Set.of(scope.clientId()), Set.of(scope.engagementId()));
    }

    private ReviewQueueService queue(TenantGuard tenants) {
        return new ReviewQueueService(tenants, new ReviewQueueRepository(dataSource, schema));
    }

    @Test
    void listsFiltersRecordsAndReopensWithoutChangingEvidence() {
        var evidence = imports.findSource(scope, first).orElseThrow();
        var service = queue(guard);
        var page = service.list(scope, token, "PENDING", null, 1);
        assertEquals(1, page.items().size());
        assertEquals(page.items().getFirst().sourceLogId(), page.nextAfter());
        var rest = service.list(scope, token, "PENDING", page.nextAfter(), 1);
        assertEquals(Set.of(first, second),
                Set.of(page.items().getFirst().sourceLogId(), rest.items().getFirst().sourceLogId()));
        assertNull(rest.nextAfter());
        assertNull(page.items().getFirst().review().actorId());

        service.record(scope, token, first, "REVIEWED", 0);
        var item = queue(guard).list(scope, token, "REVIEWED", null, 10).items().getFirst();
        assertEquals(first, item.sourceLogId());
        assertEquals(evidence.reviewState(), item.sourceReviewState());
        assertEquals(actor, item.review().actorId());
        assertNotNull(item.review().decidedAt());
        assertEquals(1, item.review().revision());
        assertEquals(second, service.list(scope, token, "PENDING", null, 10).items().getFirst().sourceLogId());

        service.record(scope, token, first, "PENDING", 1);
        assertEquals(0, service.list(scope, token, "REVIEWED", null, 10).items().size());
        var reopened = service.list(scope, token, "PENDING", null, 10).items().stream()
                .filter(row -> row.sourceLogId().equals(first)).findFirst().orElseThrow();
        assertEquals(EvidenceDisposition.PENDING, reopened.review().disposition());
        assertEquals(2, reopened.review().revision());
        assertEquals(2L, jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_evidence_dispositions",
                Long.class));
        assertEquals(evidence, imports.findSource(scope, first).orElseThrow());
    }

    @Test
    void rejectsInvalidUnauthorizedAndStaleDecisionsWithoutAppendingRows() {
        var original = imports.findSource(scope, first).orElseThrow();
        var service = queue(guard);
        var viewer = queue(new TenantGuard(sessions, ignored -> principal(Role.CLIENT_VIEWER)));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> viewer.record(scope, token, first, "REVIEWED", 0)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> service.record(addScope(), token, first, "REVIEWED", 0)).getMessage());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class,
                () -> service.record(scope, token, first, "UNKNOWN", 0)).kind());
        assertEquals(ApiErrorKind.CONFLICT, assertThrows(ApiException.class,
                () -> service.record(scope, token, first, "LINKED", 0)).kind());
        assertEquals(ApiErrorKind.CONFLICT, assertThrows(ApiException.class,
                () -> service.record(scope, token, UUID.randomUUID(), "REVIEWED", 0)).kind());
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_evidence_dispositions", Long.class));

        service.record(scope, token, first, "NOT_ACTIONABLE", 0);
        assertEquals(ApiErrorKind.CONFLICT, assertThrows(ApiException.class,
                () -> service.record(scope, token, first, "REVIEWED", 0)).kind());
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_evidence_dispositions", Long.class));
        assertEquals(first, service.list(scope, token, "NOT_ACTIONABLE", null, 10).items().getFirst().sourceLogId());
        assertEquals(original, imports.findSource(scope, first).orElseThrow());
    }

    private FindingEvidenceService associations() {
        return new FindingEvidenceService(guard, new FindingEvidenceRepository(dataSource, schema));
    }

    private UUID addFinding(TrustedScope owner) {
        UUID finding = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_findings VALUES (?, ?, ?, ?)",
                owner.organizationId(), owner.clientId(), finding, "Synthetic finding");
        return finding;
    }

    @Test
    void linksImportedIdsInBothDirectionsAndKeepsOriginalProvenance() {
        var originalFirst = imports.findSource(scope, first).orElseThrow();
        var originalSecond = imports.findSource(scope, second).orElseThrow();
        UUID finding = addFinding(scope);
        UUID otherFinding = addFinding(scope);
        var service = associations();
        service.link(scope, token, finding, first);
        service.link(scope, token, finding, second);
        service.link(scope, token, otherFinding, first);

        var reloaded = associations();
        var links = reloaded.list(scope, token, finding, null, 10).items();
        assertEquals(2, links.size());
        assertEquals(Set.of(first, second), Set.copyOf(links.stream().map(FindingSourceLink::source)
                .map(source -> source.sourceLogId()).toList()));
        for (var link : links) {
            assertEquals(finding, link.finding().findingId());
            assertEquals(scope.engagementId(), link.source().engagementId());
            assertEquals(scope.issuerNamespace(), link.source().issuerNamespace());
        }
        assertEquals(first, reloaded.list(scope, token, otherFinding, null, 1).items().getFirst().source().sourceLogId());
        var page = reloaded.list(scope, token, finding, null, 1);
        assertEquals(page.items().getFirst().source().sourceLogId(), page.nextAfter());
        var remainder = reloaded.list(scope, token, finding, page.nextAfter(), 1);
        assertEquals(links.get(1), remainder.items().getFirst());
        assertNull(remainder.nextAfter());

        var review = queue(guard);
        assertEquals(2, review.list(scope, token, "PENDING", null, 10).items().size());
        review.record(scope, token, first, "LINKED", 0);
        assertEquals(first, review.list(scope, token, "LINKED", null, 10).items().getFirst().sourceLogId());
        assertEquals(originalFirst, imports.findSource(scope, first).orElseThrow());
        assertEquals(originalSecond, imports.findSource(scope, second).orElseThrow());
    }

    @Test
    void refusesForeignAndDuplicateAssociationsWithoutLeavingOrphans() {
        var original = imports.findSource(scope, first).orElseThrow();
        var service = associations();
        UUID finding = addFinding(scope);
        var foreign = addScope();
        UUID foreignFinding = addFinding(foreign);
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other-issuer");

        service.link(scope, token, finding, first);
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> service.link(foreign, token, foreignFinding, first)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> service.list(foreign, token, finding, null, 10)).getMessage());
        assertEquals(ApiErrorKind.NOT_FOUND, assertThrows(ApiException.class,
                () -> service.link(scope, token, foreignFinding, first)).kind());
        assertEquals(ApiErrorKind.NOT_FOUND, assertThrows(ApiException.class,
                () -> service.link(scope, token, finding, UUID.randomUUID())).kind());
        assertEquals(ApiErrorKind.NOT_FOUND, assertThrows(ApiException.class,
                () -> service.link(otherIssuer, token, finding, first)).kind());
        assertEquals(ApiErrorKind.CONFLICT, assertThrows(ApiException.class,
                () -> service.link(scope, token, finding, first)).kind());
        assertEquals(0, service.list(otherIssuer, token, finding, null, 10).items().size());
        assertEquals(1, service.list(scope, token, finding, null, 10).items().size());
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_finding_source_links", Long.class));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_evidence_dispositions", Long.class));
        assertEquals(original, imports.findSource(scope, first).orElseThrow());
    }
}
