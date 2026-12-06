package io.muzoo.ssc.rescore.sla;

import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.sla.SlaExceptionStore.Change;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class SlaExceptionPersistenceTest {
    private static final Instant START = Instant.parse("2026-10-31T13:00:00Z");
    private static final Instant ORIGINAL_DUE = Instant.parse("2026-11-02T13:00:00Z");
    private static final Instant EXTENDED_DUE = Instant.parse("2026-11-04T13:00:00Z");
    private static final Instant NOW = Instant.parse("2026-11-01T10:00:00Z");
    private final UUID organization = UUID.randomUUID();
    private final UUID client = UUID.randomUUID();
    private final UUID engagement = UUID.randomUUID();
    private final UUID finding = UUID.fromString("f3ac3abe-28cb-46a3-b25e-47cebb403a2a");
    private final UUID lead = UUID.randomUUID();
    private final UUID auditor = UUID.randomUUID();
    private final TrustedScope scope = new TrustedScope(organization, client, engagement, "fixture");

    private JdbcTemplate jdbc;
    private String schema;
    private String leadToken;
    private String auditorToken;
    private TenantGuard guard;
    private SlaExceptionStore store;
    private SlaExceptionService exceptions;

    @BeforeEach
    void prepareDisposableSchema() {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci", System.getenv("SPRING_DATASOURCE_URL"));
        var dataSource = new DriverManagerDataSource(System.getenv("SPRING_DATASOURCE_URL"),
                System.getenv("SPRING_DATASOURCE_USERNAME"), System.getenv("SPRING_DATASOURCE_PASSWORD"));
        jdbc = new JdbcTemplate(dataSource);
        schema = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        var migrations = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session11", "classpath:db/migration-session12-review",
                        "classpath:db/migration-session15-sla", "classpath:db/migration-session16-sla").load();
        assertEquals(6, migrations.migrate().migrationsExecuted);
        assertEquals(0, migrations.migrate().migrationsExecuted);
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", organization);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", organization, client);
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)", organization, client, engagement);
        jdbc.update("""
                INSERT INTO %s.ci_findings
                    (organization_id, client_id, finding_id, title, authoring_engagement_id, authoring_issuer,
                     created_by, create_request_id, description, impact, remediation, status, revision)
                VALUES (?, ?, ?, 'Synthetic finding', ?, ?, ?, ?, 'Description', 'Impact', 'Remediation', 'FINALIZED', 3)
                """.formatted(schema), organization, client, finding, engagement, scope.issuerNamespace(),
                auditor, UUID.randomUUID());
        var policy = new SlaPolicy(new SlaPolicy.Key(organization, client, 1),
                Instant.parse("2026-01-01T00:00:00Z"), SlaPolicy.EventKind.FINALIZED, Level.HIGH,
                SlaPolicy.TimeBasis.ELAPSED, SlaPolicy.parseZone("America/New_York"), 2, Set.of());
        var policies = new SlaPolicyStore(jdbc, schema);
        policies.insert(policy);
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);
        var sessions = new SessionRegistry(clock, Duration.ofHours(1));
        var memberships = Map.of(
                lead, new Principal(organization, Role.LEAD_AUDITOR, Set.of(client), Set.of(engagement)),
                auditor, new Principal(organization, Role.AUDITOR, Set.of(client), Set.of(engagement)));
        guard = new TenantGuard(sessions, memberships::get);
        leadToken = sessions.issue(new SessionRegistry.Identity(lead, organization)).token();
        auditorToken = sessions.issue(new SessionRegistry.Identity(auditor, organization)).token();
        store = new SlaExceptionStore(jdbc, schema);
        var deadline = new SlaService(clock).calculate(policies.require(policy.key()),
                new SlaService.StartEvent(finding, SlaPolicy.EventKind.FINALIZED, START), Level.HIGH, Duration.ZERO);
        assertTrue(store.assign(scope, deadline));
        exceptions = new SlaExceptionService(guard, store, clock);
    }

    @AfterEach
    void dropDisposableSchema() {
        if (schema != null) {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    @Test
    void leadExtensionPreservesPolicyAndOriginalDeadlineAndRecordsAnAuditEvent() {
        var initial = exceptions.read(scope, leadToken, finding);
        assertEquals(0, initial.revision());
        assertEquals(ORIGINAL_DUE, initial.dueAt());

        var change = exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE, " Owner review ");
        assertEquals(new Change(1, ORIGINAL_DUE, EXTENDED_DUE, lead, "Owner review", NOW), change);
        var persisted = new SlaExceptionStore(jdbc, schema).find(scope, finding).orElseThrow();
        assertEquals(1, persisted.policyVersion());
        assertEquals("America/New_York", persisted.timezone());
        assertEquals(START, persisted.startedAt());
        assertEquals(ORIGINAL_DUE, persisted.originalDueAt());
        assertEquals(EXTENDED_DUE, persisted.dueAt());
        assertEquals(change, persisted.latest());
    }

    @Test
    void deniedAndInvalidExtensionsCannotChangeTheAssignmentOrEraseHistory() {
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exceptions.extend(scope, auditorToken, finding, 0, EXTENDED_DUE, "Reason")).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exceptions.read(scope, auditorToken, finding)).getMessage());
        var wrongIssuer = new TrustedScope(organization, client, engagement, "another-issuer");
        assertRejection("SLA_ASSIGNMENT_NOT_FOUND",
                () -> exceptions.extend(wrongIssuer, leadToken, finding, 0, EXTENDED_DUE, "Reason"));
        var otherEngagement = new TrustedScope(organization, client, UUID.randomUUID(), scope.issuerNamespace());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exceptions.read(otherEngagement, leadToken, finding)).getMessage());
        assertRejection("INVALID_SLA_EXTENSION",
                () -> exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE, " "));
        assertRejection("INVALID_SLA_EXTENSION",
                () -> exceptions.extend(scope, leadToken, finding, 0, ORIGINAL_DUE.minusSeconds(1), "Reason"));
        assertEquals(0, extensionCount());
        var committed = exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE, "Reviewed");
        assertRejection("SLA_REVISION_CONFLICT",
                () -> exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE.plusSeconds(1), "Replay"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update("UPDATE " + schema + ".ci_sla_assignments SET original_due_at=original_due_at"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update("DELETE FROM " + schema + ".ci_sla_extensions"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.execute("TRUNCATE " + schema + ".ci_sla_extensions"));
        var persisted = exceptions.read(scope, leadToken, finding);
        assertEquals(ORIGINAL_DUE, persisted.originalDueAt());
        assertEquals(committed, persisted.latest());
        assertEquals(1, extensionCount());
    }

    @Test
    void concurrentExtensionsAtTheSameRevisionAcceptExactlyOneAuditRecord() throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> attemptExtension(start, EXTENDED_DUE));
            var second = executor.submit(() -> attemptExtension(start, EXTENDED_DUE.plusSeconds(60)));
            start.countDown();
            assertEquals(Set.of("ACCEPTED", "SLA_REVISION_CONFLICT"),
                    Set.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)));
        }
        var latest = exceptions.read(scope, leadToken, finding);
        assertEquals(1, latest.revision());
        assertEquals(ORIGINAL_DUE, latest.latest().priorDueAt());
        assertTrue(Set.of(EXTENDED_DUE, EXTENDED_DUE.plusSeconds(60)).contains(latest.dueAt()));
        assertEquals(1, extensionCount());
    }

    @Test
    void detailAndOfflineProjectionAgreeWithTheSharedClientFixture() {
        var presentation = new SlaPresentation(exceptions, Clock.fixed(NOW, ZoneOffset.UTC));
        exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE, "Owner review");
        var json = JsonMapper.builder().build();
        var fixture = json.readTree(Path.of("..", "fixtures", "session-16-sla.json").toFile());
        var detail = presentation.detail(scope, leadToken, finding);
        var projection = presentation.projectForOfflineExport(scope, leadToken, finding);
        assertEquals(fixture.get("detail"), json.valueToTree(detail));
        assertEquals(fixture.get("projection"), json.readTree(projection));
    }

    @Test
    void serverClockMarksDueAsOverdueAndExportAlwaysReadsTheLatestAuthorizedDeadline() {
        var initial = new SlaPresentation(exceptions, Clock.fixed(NOW, ZoneOffset.UTC));
        assertEquals(SlaPresentation.ClockStatus.ON_TRACK, initial.detail(scope, leadToken, finding).clockStatus());
        exceptions.extend(scope, leadToken, finding, 0, EXTENDED_DUE, "Internal rationale");
        var atDeadline = new SlaPresentation(exceptions, Clock.fixed(EXTENDED_DUE, ZoneOffset.UTC));
        var fresh = atDeadline.detail(scope, leadToken, finding);
        assertEquals(SlaPresentation.ClockStatus.OVERDUE, fresh.clockStatus());
        assertEquals("1", fresh.revision());
        assertEquals(EXTENDED_DUE.toString(), fresh.dueAt());

        var json = JsonMapper.builder().build();
        var projection = json.readTree(atDeadline.projectForOfflineExport(scope, leadToken, finding));
        assertEquals(EXTENDED_DUE.toString(), projection.get("dueAt").asString());
        assertFalse(projection.has("overrideRationale"));
        assertFalse(projection.has("actorId"));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> atDeadline.projectForOfflineExport(scope, auditorToken, finding)).getMessage());
        assertEquals(1, extensionCount());

        var fractionalDue = EXTENDED_DUE.plusSeconds(1).plusNanos(1000);
        exceptions.extend(scope, leadToken, finding, 1, fractionalDue, "Subsecond fixture");
        assertRejection("SLA_EXPORT_UNSUPPORTED_TIMESTAMP",
                () -> atDeadline.projectForOfflineExport(scope, leadToken, finding));
        assertEquals(fractionalDue, exceptions.read(scope, leadToken, finding).dueAt());
        assertEquals(2, extensionCount());
    }

    private String attemptExtension(CountDownLatch start, Instant dueAt) throws InterruptedException {
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Test start was not released");
        }
        try {
            exceptions.extend(scope, leadToken, finding, 0, dueAt, "Reviewed");
            return "ACCEPTED";
        } catch (IllegalArgumentException rejected) {
            return rejected.getMessage();
        }
    }

    private int extensionCount() {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_sla_extensions", Integer.class);
    }

    private static void assertRejection(String code, Runnable action) {
        assertEquals(code, assertThrows(IllegalArgumentException.class, action::run).getMessage());
    }
}
