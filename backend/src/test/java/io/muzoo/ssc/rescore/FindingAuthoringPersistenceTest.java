package io.muzoo.ssc.rescore;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.domain.CvssAssessment.Severity;
import io.muzoo.ssc.rescore.domain.Finding;
import io.muzoo.ssc.rescore.domain.Finding.DraftText;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import io.muzoo.ssc.rescore.domain.FindingReference.Type;
import io.muzoo.ssc.rescore.domain.SourceLogIdentity;
import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.FindingEvidenceRepository;
import io.muzoo.ssc.rescore.repository.FindingRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.FindingService;
import io.muzoo.ssc.rescore.service.FindingCvssService;
import io.muzoo.ssc.rescore.service.FindingReferenceService;
import io.muzoo.ssc.rescore.service.PriorityService;
import io.muzoo.ssc.rescore.service.FindingReviewService;
import io.muzoo.ssc.rescore.service.FindingReviewService.Transition;
import io.muzoo.ssc.rescore.service.FindingDedupService;
import io.muzoo.ssc.rescore.service.FindingDedupService.GroupingKey;
import io.muzoo.ssc.rescore.service.FindingDedupService.Observation;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class FindingAuthoringPersistenceTest {
    private static final DraftText DRAFT = new DraftText("Synthetic finding", "Synthetic description",
            "Synthetic impact", "Synthetic remediation");

    private static final DraftText UPDATED = new DraftText("Updated title", "Updated description",
            "Updated impact", "Updated remediation");

    private static final String BASE_VECTOR = "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:H/SI:H/SA:H";
    private static final String ENRICHED_VECTOR = BASE_VECTOR + "/E:A/CR:H/IR:H/AR:H/MAV:L/MAT:P";

    private static final LocalDate VERIFIED_DATE = LocalDate.of(2026, 11, 25);
    private static final Clock FIXTURE_CLOCK = Clock.fixed(Instant.parse("2026-11-25T00:00:00Z"), ZoneOffset.UTC);
    private static final String CVE = "CVE-2026-123456";
    private static final String CVE_URL = "https://www.cve.org/CVERecord?id=" + CVE;
    private static final String CWE_URL = "https://cwe.mitre.org/data/definitions/79.html";
    private static final String OWASP_URL = "https://owasp.org/Top10/2025/";

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;
    private String schema;
    private TrustedScope scope;
    private ImportRepository imports;
    private FindingRepository findings;
    private UUID source;
    private UUID secondSource;
    private UUID actor;
    private SessionRegistry sessions;

    @BeforeEach
    void prepareDisposableDatabase() throws Exception {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci", System.getenv("SPRING_DATASOURCE_URL"));
        schema = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema).createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10")
                .load().migrate();
        scope = new TrustedScope(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "synthetic");
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", scope.organizationId());
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", scope.organizationId(), scope.clientId());
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)",
                scope.organizationId(), scope.clientId(), scope.engagementId());
        UUID preexisting = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_findings VALUES (?, ?, ?, ?)",
                scope.organizationId(), scope.clientId(), preexisting, "Preexisting finding");
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10", "classpath:db/migration-session11").load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
        assertEquals("Preexisting finding", jdbc.queryForObject(
                "SELECT title FROM " + schema + ".ci_findings WHERE finding_id=?", String.class, preexisting));
        imports = new ImportRepository(dataSource, schema);
        var fixture = Path.of("fixtures", "research-multilog.json");
        var staged = new LegacyResearchParser().stage(
                Files.readAllBytes(Files.exists(fixture) ? fixture : Path.of("..").resolve(fixture)));
        imports.record(scope, staged);
        source = staged.logs().getFirst().sourceLogId();
        secondSource = staged.logs().get(1).sourceLogId();
        actor = UUID.randomUUID();
        sessions = new SessionRegistry(Clock.systemUTC(), Duration.ofMinutes(5));
        findings = new FindingRepository(dataSource, schema);
        assertTrue(findings.find(scope, preexisting).isEmpty());
    }

    @Test
    void savesAndReloadsDistinctFindingIdWithOriginalSourceLink() {
        var original = imports.findSource(scope, source).orElseThrow();
        UUID id = UUID.randomUUID();
        assertTrue(findings.insert(scope, id, actor, UUID.randomUUID(), source, DRAFT));
        var reloaded = new FindingRepository(dataSource, schema).find(scope, id).orElseThrow();
        assertEquals(id, reloaded.identity().findingId());
        assertNotEquals(source, id);
        assertEquals(DRAFT, reloaded.text());
        assertEquals(Finding.Status.DRAFT, reloaded.status());
        assertEquals(1, reloaded.revision());
        assertEquals(List.of(source), reloaded.sourceLogIds());
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsMissingSourceAndConcurrentRequestReplayWithoutOrphans() throws Exception {
        var original = imports.findSource(scope, source).orElseThrow();
        UUID request = UUID.randomUUID();
        assertFalse(findings.insert(scope, UUID.randomUUID(), actor, request, UUID.randomUUID(), DRAFT));
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        Callable<String> attempt = () -> {
            ready.countDown();
            assertTrue(start.await(5, TimeUnit.SECONDS));
            try {
                assertTrue(findings.insert(scope, UUID.randomUUID(), actor, request, source, DRAFT));
                return "CREATED";
            } catch (DuplicateKeyException duplicate) {
                return "DUPLICATE";
            }
        };
        try (var threads = Executors.newFixedThreadPool(2)) {
            var first = threads.submit(attempt);
            var second = threads.submit(attempt);
            boolean bothReady = ready.await(5, TimeUnit.SECONDS);
            start.countDown();
            assertTrue(bothReady);
            assertEquals(List.of("CREATED", "DUPLICATE"),
                    java.util.stream.Stream.of(first.get(10, TimeUnit.SECONDS),
                            second.get(10, TimeUnit.SECONDS)).sorted().toList());
        }
        assertThrows(DuplicateKeyException.class,
                () -> findings.insert(scope, UUID.randomUUID(), actor, request, source, DRAFT));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_findings WHERE create_request_id=?", Long.class, request));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_finding_source_links", Long.class));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void auditorCreatesAndEditsWhileScopedLeadReadsLatestVersion() {
        var original = imports.findSource(scope, source).orElseThrow();
        String auditor = token(actor);
        String reviewer = token(UUID.randomUUID());
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var lead = service(Role.LEAD_AUDITOR, Set.of(scope.engagementId()));
        var first = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        UUID id = first.identity().findingId();
        var second = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        assertEquals(first, lead.read(scope, reviewer, id));

        var edited = author.edit(scope, auditor, id, first.revision(), UPDATED);
        assertEquals(first.identity(), edited.identity());
        assertEquals(2, edited.revision());
        assertEquals(UPDATED, edited.text());
        assertEquals(List.of(source), edited.sourceLogIds());
        assertEquals(edited, lead.read(scope, reviewer, id));
        var page = lead.list(scope, reviewer, null, 1);
        assertEquals(page.items().getFirst().identity().findingId(), page.nextAfter());
        var remaining = lead.list(scope, reviewer, page.nextAfter(), 1);
        assertNull(remaining.nextAfter());
        assertEquals(Set.of(edited, second), Set.of(page.items().getFirst(), remaining.items().getFirst()));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsNonmembersStaleWritesAndOutOfScopeDiscovery() {
        var original = imports.findSource(scope, source).orElseThrow();
        String auditor = token(actor);
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        UUID request = UUID.randomUUID();
        var created = author.create(scope, auditor, request, source, DRAFT);
        UUID id = created.identity().findingId();
        var nonmember = service(Role.AUDITOR, Set.of());
        var viewer = service(Role.CLIENT_VIEWER, Set.of(scope.engagementId()));

        assertError(ApiErrorKind.FORBIDDEN, () -> nonmember.edit(scope, auditor, id, 1, UPDATED));
        assertError(ApiErrorKind.FORBIDDEN, () -> nonmember.edit(scope, auditor, UUID.randomUUID(), 1, UPDATED));
        assertError(ApiErrorKind.FORBIDDEN, () -> nonmember.list(scope, auditor, null, 10));
        assertError(ApiErrorKind.FORBIDDEN, () -> viewer.read(scope, auditor, id));
        assertError(ApiErrorKind.UNAUTHENTICATED, () -> author.read(scope, "", id));
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        assertError(ApiErrorKind.NOT_FOUND, () -> author.read(otherIssuer, auditor, id));
        assertError(ApiErrorKind.NOT_FOUND, () -> author.edit(otherIssuer, auditor, id, 1, UPDATED));
        assertTrue(author.list(otherIssuer, auditor, null, 10).items().isEmpty());

        assertError(ApiErrorKind.NOT_FOUND,
                () -> author.create(scope, auditor, UUID.randomUUID(), UUID.randomUUID(), DRAFT));
        assertError(ApiErrorKind.CONFLICT, () -> author.create(scope, auditor, request, source, UPDATED));
        assertError(ApiErrorKind.BAD_REQUEST, () -> author.edit(scope, auditor, id, 0, UPDATED));
        assertEquals(created, author.read(scope, auditor, id));

        var edited = author.edit(scope, auditor, id, 1, UPDATED);
        assertError(ApiErrorKind.CONFLICT, () -> author.edit(scope, auditor, id, 1, DRAFT));
        assertEquals(edited, author.read(scope, auditor, id));
        assertEquals(List.of(edited), author.list(scope, auditor, null, 10).items());
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void submittedFindingCanBeFinalizedByIndependentScopedLead() {
        migrateReview();
        var original = imports.findSource(scope, source).orElseThrow();
        var leadId = UUID.randomUUID();
        var review = reviewService(leadId);
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        String auditorToken = token(actor);
        String leadToken = token(leadId);
        var draft = author.create(scope, auditorToken, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();

        var submitted = review.transition(scope, auditorToken, id, 1, Transition.SUBMIT);
        assertEquals(Finding.Status.IN_REVIEW, submitted.status());
        assertEquals(2, submitted.revision());
        var finished = review.transition(scope, leadToken, id, 2, Transition.FINALIZE);
        assertEquals(Finding.Status.FINALIZED, finished.status());
        assertEquals(3, finished.revision());
        assertEquals(draft.identity(), finished.identity());
        assertEquals(DRAFT, finished.text());
        assertEquals(List.of(source), finished.sourceLogIds());
        assertError(ApiErrorKind.CONFLICT, () -> author.edit(scope, auditorToken, id, 3, UPDATED));
        assertEquals(finished, author.read(scope, auditorToken, id));
        assertEquals(List.of(actor, leadId), jdbc.queryForList("SELECT actor_id FROM " + schema
                + ".ci_finding_review_audit WHERE finding_id=? ORDER BY revision", UUID.class, id));
        assertEquals(List.of("DRAFT:IN_REVIEW", "IN_REVIEW:FINALIZED"), jdbc.queryForList(
                "SELECT prior_status || ':' || result_status FROM " + schema
                        + ".ci_finding_review_audit WHERE finding_id=? ORDER BY revision", String.class, id));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsSkippedReviewUnauthorizedApprovalAndChangesAfterSubmission() {
        migrateReview();
        var original = imports.findSource(scope, source).orElseThrow();
        var leadId = UUID.randomUUID();
        var review = reviewService(leadId);
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        String lead = token(leadId);
        String auditor = token(actor);
        var draft = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();

        assertError(ApiErrorKind.CONFLICT, () -> review.transition(scope, lead, id, 1, Transition.FINALIZE));
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        assertError(ApiErrorKind.NOT_FOUND, () -> review.transition(otherIssuer, lead, id, 1, Transition.SUBMIT));
        assertEquals(draft, author.read(scope, auditor, id));
        assertEquals(0L, reviewAuditCount(id));
        var submitted = review.transition(scope, lead, id, 1, Transition.SUBMIT);
        assertError(ApiErrorKind.CONFLICT, () -> review.transition(scope, lead, id, 2, Transition.FINALIZE));
        assertError(ApiErrorKind.FORBIDDEN, () -> review.transition(scope, auditor, id, 2, Transition.FINALIZE));
        assertError(ApiErrorKind.CONFLICT, () -> review.transition(scope, lead, id, 1, Transition.WITHDRAW));
        assertError(ApiErrorKind.CONFLICT, () -> author.edit(scope, auditor, id, 2, UPDATED));
        assertEquals(submitted, author.read(scope, auditor, id));
        assertEquals(1L, reviewAuditCount(id));

        var withdrawn = review.transition(scope, lead, id, 2, Transition.WITHDRAW);
        assertEquals(Finding.Status.WITHDRAWN, withdrawn.status());
        assertError(ApiErrorKind.CONFLICT, () -> review.transition(scope, auditor, id, 3, Transition.SUBMIT));
        assertError(ApiErrorKind.CONFLICT, () -> author.edit(scope, auditor, id, 3, UPDATED));
        assertEquals(withdrawn, author.read(scope, auditor, id));
        assertEquals(2L, reviewAuditCount(id));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void groupsMatchingObservationsUnderOriginalFindingAndSourceIds() {
        migrateGrouping();
        var original = imports.findSource(scope, source).orElseThrow();
        var second = imports.findSource(scope, secondSource).orElseThrow();
        String auditor = token(actor);
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var grouped = dedupService();
        var draft = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();
        var key = new GroupingKey(UUID.randomUUID(), UUID.randomUUID());

        var receipt = grouped.attach(scope, auditor, id, 1,
                observation(scope, source, key), observation(scope, secondSource, key));
        assertEquals(new FindingDedupService.Attachment(id, 2), receipt);
        var reloaded = author.read(scope, auditor, id);
        assertEquals(draft.identity(), reloaded.identity());
        assertEquals(2, reloaded.revision());
        assertEquals(DRAFT, reloaded.text());
        assertEquals(Set.of(source, secondSource), Set.copyOf(reloaded.sourceLogIds()));
        assertEquals(List.of(reloaded), author.list(scope, auditor, null, 10).items());
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
        assertEquals(second, imports.findSource(scope, secondSource).orElseThrow());
    }

    @Test
    void rejectsUnrelatedAndCrossScopeObservationsAndRollsBackDuplicateLinks() {
        migrateGrouping();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var grouped = dedupService();
        String auditor = token(actor);
        var draft = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();
        var key = new GroupingKey(UUID.randomUUID(), UUID.randomUUID());
        var first = observation(scope, source, key);
        var second = observation(scope, secondSource, key);
        var otherTenant = new TrustedScope(UUID.randomUUID(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace());
        var otherEngagement = new TrustedScope(scope.organizationId(), scope.clientId(), UUID.randomUUID(),
                scope.issuerNamespace());
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        var unrelated = new GroupingKey(UUID.randomUUID(), key.assetId());
        var otherAsset = new GroupingKey(key.vulnerabilityId(), UUID.randomUUID());
        var original = imports.findSource(scope, source).orElseThrow();
        var incoming = imports.findSource(scope, secondSource).orElseThrow();
        var legacyWriter = new FindingEvidenceRepository(dataSource, schema);
        var additionalLink = new FindingSourceLink(draft.identity(), second.source());
        assertFalse(legacyWriter.insert(additionalLink));

        for (var foreignScope : List.of(otherTenant, otherEngagement, otherIssuer)) {
            assertError(ApiErrorKind.BAD_REQUEST, () -> grouped.attach(scope, auditor, id, 1, first,
                    observation(foreignScope, secondSource, key)));
        }
        assertError(ApiErrorKind.FORBIDDEN, () -> grouped.attach(otherTenant, auditor, id, 1, first, second));
        for (var unmatched : List.of(unrelated, otherAsset)) {
            assertError(ApiErrorKind.BAD_REQUEST, () -> grouped.attach(scope, auditor, id, 1, first,
                    observation(scope, secondSource, unmatched)));
        }
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 1, second, first));
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 1, first,
                observation(scope, UUID.randomUUID(), key)));
        assertEquals(draft, author.read(scope, auditor, id));

        var competingDraft = author.create(scope, auditor, UUID.randomUUID(), source, UPDATED);
        assertEquals(2, grouped.attach(scope, auditor, id, 1, first, second).revision());
        var current = author.read(scope, auditor, id);
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 1, first, second));
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 2, first, second));
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 2,
                observation(scope, source, unrelated), observation(scope, secondSource, unrelated)));
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor,
                competingDraft.identity().findingId(), 1, first, second));
        assertEquals(current, author.read(scope, auditor, id));
        assertEquals(competingDraft, author.read(scope, auditor, competingDraft.identity().findingId()));

        var submitted = reviewService(UUID.randomUUID()).transition(scope, auditor, id, 2, Transition.SUBMIT);
        assertError(ApiErrorKind.CONFLICT, () -> grouped.attach(scope, auditor, id, 3, first, second));
        assertEquals(submitted, author.read(scope, auditor, id));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
        assertEquals(incoming, imports.findSource(scope, secondSource).orElseThrow());
        assertEquals(3L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_finding_source_links", Long.class));
    }

    @Test
    void storesAndReloadsExactCvssAssessmentWithProvenance() {
        migrateCvss();
        var original = imports.findSource(scope, source).orElseThrow();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var scoring = scoringService();
        String auditor = token(actor);
        var draft = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();
        assertTrue(scoring.current(scope, auditor, id).isEmpty());

        var saved = scoring.save(scope, auditor, id, 1, ENRICHED_VECTOR);
        assertEquals(saved, scoringService().current(scope, auditor, id).orElseThrow());
        assertEquals(2, saved.findingRevision());
        assertEquals(actor, saved.scoredBy());
        assertNotNull(saved.recordedAt());
        assertEquals(ENRICHED_VECTOR, saved.assessment().vector());
        assertEquals(new BigDecimal("10.0"), saved.assessment().baseScore());
        assertEquals(new BigDecimal("8.9"), saved.assessment().score());
        assertEquals("CVSS-BTE", saved.assessment().nomenclature().label());
        assertEquals(Severity.HIGH, saved.assessment().severity());
        assertEquals("us.springett:cvss-calculator:1.5.1", saved.assessment().engine());
        assertEquals("4.0", jdbc.queryForObject("SELECT standard_version FROM " + schema
                + ".ci_finding_cvss WHERE finding_id=?", String.class, id));
        var rescored = scoring.save(scope, auditor, id, 2, BASE_VECTOR);
        assertEquals(rescored, scoringService().current(scope, auditor, id).orElseThrow());
        assertEquals(3, rescored.findingRevision());
        assertEquals(List.of(ENRICHED_VECTOR, BASE_VECTOR), jdbc.queryForList("SELECT vector FROM " + schema
                + ".ci_finding_cvss WHERE finding_id=? ORDER BY finding_revision", String.class, id));
        var persisted = author.read(scope, auditor, id);
        assertEquals(3, persisted.revision());
        assertEquals(draft.text(), persisted.text());
        assertEquals(draft.sourceLogIds(), persisted.sourceLogIds());
        assertEquals(draft.status(), persisted.status());
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsInvalidStaleAndFinalizedCvssEditsWithoutChangingAssessment() {
        migrateCvss();
        var original = imports.findSource(scope, source).orElseThrow();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var scoring = scoringService();
        String auditor = token(actor);
        var id = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT).identity().findingId();
        var saved = scoring.save(scope, auditor, id, 1, ENRICHED_VECTOR);
        assertError(ApiErrorKind.CONFLICT, () -> scoring.save(scope, auditor, id, 1, BASE_VECTOR));
        var foreignIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        assertError(ApiErrorKind.NOT_FOUND, () -> scoring.save(foreignIssuer, auditor, id, 2, BASE_VECTOR));
        assertError(ApiErrorKind.NOT_FOUND, () -> scoring.current(foreignIssuer, auditor, id));
        assertError(ApiErrorKind.UNAUTHENTICATED, () -> scoring.current(scope, "untrusted", id));

        UUID lead = UUID.randomUUID();
        var review = reviewService(lead);
        review.transition(scope, auditor, id, 2, Transition.SUBMIT);
        assertError(ApiErrorKind.CONFLICT, () -> scoring.save(scope, auditor, id, 3, BASE_VECTOR));
        var finalized = review.transition(scope, token(lead), id, 3, Transition.FINALIZE);
        assertError(ApiErrorKind.BAD_REQUEST, () -> scoring.save(scope, auditor, id, 4, BASE_VECTOR + "/E:invalid"));
        assertError(ApiErrorKind.CONFLICT, () -> scoring.save(scope, auditor, id, 4, BASE_VECTOR));
        assertEquals(finalized, author.read(scope, auditor, id));
        assertEquals(saved, scoring.current(scope, auditor, id).orElseThrow());
        assertEquals(1L, cvssCount(id));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void concurrentCvssEditsAtSameRevisionAppendOnlyOneAssessment() throws Exception {
        migrateCvss();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var scoring = scoringService();
        String auditor = token(actor);
        var id = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT).identity().findingId();
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var first = workers.submit(() -> attemptScore(scoring, auditor, id, start, BASE_VECTOR));
            var second = workers.submit(() -> attemptScore(scoring, auditor, id, start, ENRICHED_VECTOR));
            start.countDown();
            assertEquals(Set.of("SAVED", "CONFLICT"), Set.of(first.get(10, TimeUnit.SECONDS),
                    second.get(10, TimeUnit.SECONDS)));
        }
        assertEquals(1L, cvssCount(id));
        assertEquals(2, author.read(scope, auditor, id).revision());
        assertEquals(2, scoring.current(scope, auditor, id).orElseThrow().findingRevision());
    }

    @Test
    void persistsCveCweAndOwaspReferencesWithProvenance() {
        migrateReferences();
        var original = imports.findSource(scope, source).orElseThrow();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var references = referenceService();
        String auditor = token(actor);
        var draft = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT);
        var id = draft.identity().findingId();
        assertTrue(references.list(scope, auditor, id).isEmpty());

        var cve = references.add(scope, auditor, id, 1, Type.CVE, CVE, CVE_URL, VERIFIED_DATE);
        var cwe = references.add(scope, auditor, id, 2, Type.CWE, "CWE-79", CWE_URL, VERIFIED_DATE);
        var owasp = references.add(scope, auditor, id, 3, Type.OWASP, "A01:2025", OWASP_URL, VERIFIED_DATE);
        assertEquals(List.of(cve, cwe, owasp), referenceService().list(scope, auditor, id));
        assertEquals(List.of(CVE_URL, CWE_URL, OWASP_URL),
                List.of(cve.reference().link(), cwe.reference().link(), owasp.reference().link()));
        assertEquals(List.of("CVE Program", "MITRE CWE", "OWASP Top 10"), jdbc.queryForList("SELECT source FROM "
                + schema + ".ci_finding_references WHERE finding_id=? ORDER BY finding_revision", String.class, id));
        assertEquals(VERIFIED_DATE, owasp.reference().verifiedOn());
        assertEquals(actor, owasp.recordedBy());
        assertEquals(4, owasp.findingRevision());
        assertEquals(List.of(source), author.read(scope, auditor, id).sourceLogIds());
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsInvalidAndOutOfScopeReferencesWithoutMutatingTheFinding() {
        migrateReferences();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var references = referenceService();
        String auditor = token(actor);
        var id = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT).identity().findingId();
        var saved = references.add(scope, auditor, id, 1, Type.CVE, CVE, CVE_URL, VERIFIED_DATE);
        assertError(ApiErrorKind.BAD_REQUEST, () -> references.add(scope, auditor, id, 2, Type.CVE,
                "CVE-2026-12", CVE_URL, VERIFIED_DATE));
        assertError(ApiErrorKind.BAD_REQUEST, () -> references.add(scope, auditor, id, 2, Type.CWE,
                "CWE-79", "javascript:", VERIFIED_DATE));
        assertError(ApiErrorKind.BAD_REQUEST, () -> references.add(scope, auditor, id, 2, Type.CWE,
                "CWE-79", "https://example.invalid/", VERIFIED_DATE));
        assertError(ApiErrorKind.BAD_REQUEST, () -> references.add(scope, auditor, id, 2, Type.CVE,
                CVE, CVE_URL, VERIFIED_DATE.plusDays(1)));
        assertError(ApiErrorKind.CONFLICT, () -> references.add(scope, auditor, id, 2, Type.CVE,
                CVE, CVE_URL, VERIFIED_DATE));
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        assertError(ApiErrorKind.NOT_FOUND, () -> references.list(otherIssuer, auditor, id));
        assertError(ApiErrorKind.NOT_FOUND, () -> references.add(otherIssuer, auditor, id, 2, Type.CWE,
                "CWE-79", CWE_URL, VERIFIED_DATE));
        assertError(ApiErrorKind.CONFLICT, () -> references.add(scope, auditor, id, 1, Type.CWE,
                "CWE-79", CWE_URL, VERIFIED_DATE));
        var submitted = reviewService(UUID.randomUUID()).transition(scope, auditor, id, 2, Transition.SUBMIT);
        assertError(ApiErrorKind.CONFLICT, () -> references.add(scope, auditor, id, 3, Type.CWE,
                "CWE-79", CWE_URL, VERIFIED_DATE));
        assertEquals(submitted, author.read(scope, auditor, id));
        assertEquals(List.of(saved), references.list(scope, auditor, id));
    }

    @Test
    void leadOverridesPriorityWithAuditAndUnchangedCvss() {
        migratePriority();
        var original = imports.findSource(scope, source).orElseThrow();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        String auditor = token(actor);
        var id = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT).identity().findingId();
        var score = scoringService().save(scope, auditor, id, 1, ENRICHED_VECTOR);
        UUID leadId = UUID.randomUUID();
        String lead = token(leadId);
        var priority = priorityService(leadId);
        assertTrue(priority.history(scope, lead, id, null, 10).isEmpty());

        var initial = priority.set(scope, lead, id, 2, Level.MEDIUM, "Synthetic business context");
        var override = priority.set(scope, lead, id, 3, Level.HIGH, "Customer-facing service");
        assertNull(initial.previousPriority());
        assertEquals(Level.MEDIUM, override.previousPriority());
        assertEquals(Level.HIGH, override.priority());
        assertEquals("Customer-facing service", override.rationale());
        assertEquals(leadId, override.recordedBy());
        assertNotNull(override.recordedAt());
        assertEquals(4, override.findingRevision());
        assertEquals(List.of(override, initial), priorityService(leadId).history(scope, lead, id, null, 10));
        assertEquals(List.of(initial), priority.history(scope, lead, id, 4L, 1));
        assertEquals(score, scoringService().current(scope, auditor, id).orElseThrow());
        assertEquals(1L, cvssCount(id));
        assertEquals(original, imports.findSource(scope, source).orElseThrow());
    }

    @Test
    void rejectsAndAuditsForbiddenAndUnexplainedPriorityChanges(CapturedOutput output) {
        migratePriority();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        String auditor = token(actor);
        var id = author.create(scope, auditor, UUID.randomUUID(), source, DRAFT).identity().findingId();
        var score = scoringService().save(scope, auditor, id, 1, ENRICHED_VECTOR);
        UUID leadId = UUID.randomUUID();
        String lead = token(leadId);
        var priority = priorityService(leadId);
        var initial = priority.set(scope, lead, id, 2, Level.LOW, "Synthetic business context");

        assertError(ApiErrorKind.FORBIDDEN,
                () -> priority.set(scope, auditor, id, 3, Level.HIGH, "private test rationale"));
        assertError(ApiErrorKind.BAD_REQUEST, () -> priority.set(scope, lead, id, 3, Level.HIGH, "  "));
        assertError(ApiErrorKind.CONFLICT, () -> priority.set(scope, lead, id, 3, Level.LOW, "No change"));
        assertError(ApiErrorKind.CONFLICT, () -> priority.set(scope, lead, id, 2, Level.HIGH, "Stale change"));
        var foreignIssuer = new TrustedScope(scope.organizationId(), scope.clientId(), scope.engagementId(), "other");
        assertError(ApiErrorKind.NOT_FOUND,
                () -> priority.set(foreignIssuer, lead, id, 3, Level.HIGH, "Wrong scope"));
        assertTrue(output.getAll().contains("finding_priority_change_rejected outcome=FORBIDDEN"));
        assertTrue(output.getAll().contains("finding_priority_change_rejected outcome=BAD_REQUEST"));
        assertFalse(output.getAll().contains("private test rationale"));
        assertFalse(output.getAll().contains(id.toString()));
        assertEquals(List.of(initial), priority.history(scope, lead, id, null, 10));
        assertEquals(3, author.read(scope, auditor, id).revision());
        assertEquals(score, scoringService().current(scope, auditor, id).orElseThrow());

        var review = reviewService(leadId);
        review.transition(scope, auditor, id, 3, Transition.SUBMIT);
        var finalized = review.transition(scope, lead, id, 4, Transition.FINALIZE);
        assertError(ApiErrorKind.CONFLICT,
                () -> priority.set(scope, lead, id, 5, Level.HIGH, "Finalized finding"));
        assertEquals(finalized, author.read(scope, auditor, id));
        assertEquals(List.of(initial), priority.history(scope, lead, id, null, 10));
        assertEquals(score, scoringService().current(scope, auditor, id).orElseThrow());
    }

    @Test
    void concurrentPriorityChangesProduceOneDecisionAtTheSameRevision() throws Exception {
        migratePriority();
        var author = service(Role.AUDITOR, Set.of(scope.engagementId()));
        var id = author.create(scope, token(actor), UUID.randomUUID(), source, DRAFT).identity().findingId();
        UUID leadId = UUID.randomUUID();
        String lead = token(leadId);
        var priority = priorityService(leadId);
        var initial = priority.set(scope, lead, id, 1, Level.LOW, "Initial decision");
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var first = workers.submit(() -> attemptPriority(priority, lead, id, start, Level.MEDIUM));
            var second = workers.submit(() -> attemptPriority(priority, lead, id, start, Level.HIGH));
            start.countDown();
            assertEquals(Set.of("SAVED", "CONFLICT"), Set.of(first.get(10, TimeUnit.SECONDS),
                    second.get(10, TimeUnit.SECONDS)));
        }
        var history = priority.history(scope, lead, id, null, 10);
        assertEquals(2, history.size());
        assertEquals(3, history.getFirst().findingRevision());
        assertEquals(Level.LOW, history.getFirst().previousPriority());
        assertEquals(initial, history.getLast());
    }

    private String attemptPriority(PriorityService priority, String token, UUID id, CountDownLatch start,
                                   Level level) throws InterruptedException {
        assertTrue(start.await(5, TimeUnit.SECONDS));
        try {
            priority.set(scope, token, id, 2, level, "Concurrent decision");
            return "SAVED";
        } catch (ApiException rejected) {
            return rejected.kind().name();
        }
    }

    private PriorityService priorityService(UUID leadId) {
        return new PriorityService(metadataGuard(leadId), new FindingRepository(dataSource, schema));
    }

    private void migratePriority() {
        migrateReferences();
        migrateScoringMetadata("classpath:db/migration-session14-references", "classpath:db/migration-session14-priority");
    }

    private TenantGuard metadataGuard(UUID leadId) {
        return new TenantGuard(sessions, id -> new Principal(scope.organizationId(),
                id.equals(leadId) ? Role.LEAD_AUDITOR : Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId())));
    }

    private FindingReferenceService referenceService() {
        return new FindingReferenceService(metadataGuard(null), new FindingRepository(dataSource, schema), FIXTURE_CLOCK);
    }

    private void migrateReferences() {
        migrateCvss();
        migrateScoringMetadata("classpath:db/migration-session14-references");
    }

    private void migrateScoringMetadata(String... additionalLocations) {
        List<String> locations = new java.util.ArrayList<>(List.of("classpath:db/migration",
                "classpath:db/migration-provisional", "classpath:db/migration-session07",
                "classpath:db/migration-session08", "classpath:db/migration-session10",
                "classpath:db/migration-session11", "classpath:db/migration-session12-review",
                "classpath:db/migration-session12-grouping", "classpath:db/migration-session13-cvss"));
        locations.addAll(List.of(additionalLocations));
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations(locations.toArray(String[]::new)).load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
    }

    private String attemptScore(FindingCvssService scoring, String token, UUID id, CountDownLatch start,
                                String vector) throws InterruptedException {
        if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("test start timed out");
        try {
            scoring.save(scope, token, id, 1, vector);
            return "SAVED";
        } catch (ApiException conflict) {
            return conflict.kind().name();
        }
    }

    private long cvssCount(UUID id) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_finding_cvss WHERE finding_id=?", Long.class, id);
    }

    private FindingCvssService scoringService() {
        var principal = new Principal(scope.organizationId(), Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId()));
        return new FindingCvssService(new TenantGuard(sessions, ignored -> principal), findings);
    }

    private void migrateCvss() {
        migrateGrouping();
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10", "classpath:db/migration-session11",
                        "classpath:db/migration-session12-review", "classpath:db/migration-session12-grouping",
                        "classpath:db/migration-session13-cvss").load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
    }

    private Observation observation(TrustedScope scope, UUID sourceId, GroupingKey key) {
        return new Observation(new SourceLogIdentity(scope.organizationId(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace(), sourceId), key);
    }

    private FindingDedupService dedupService() {
        var principal = new Principal(scope.organizationId(), Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId()));
        return new FindingDedupService(new TenantGuard(sessions, ignored -> principal), findings);
    }

    private void migrateGrouping() {
        migrateReview();
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10", "classpath:db/migration-session11",
                        "classpath:db/migration-session12-review", "classpath:db/migration-session12-grouping").load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
    }

    private long reviewAuditCount(UUID id) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_finding_review_audit WHERE finding_id=?", Long.class, id);
    }

    private void migrateReview() {
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08",
                        "classpath:db/migration-session10", "classpath:db/migration-session11",
                        "classpath:db/migration-session12-review").load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
    }

    private FindingReviewService reviewService(UUID leadId) {
        var guard = new TenantGuard(sessions, id -> new Principal(scope.organizationId(),
                id.equals(leadId) ? Role.LEAD_AUDITOR : Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId())));
        return new FindingReviewService(guard, findings);
    }

    private static void assertError(ApiErrorKind expected, org.junit.jupiter.api.function.Executable call) {
        var error = assertThrows(ApiException.class, call);
        assertEquals(expected, error.kind());
        assertEquals(expected.name(), error.getMessage());
        if (expected == ApiErrorKind.FORBIDDEN) assertEquals(403, error.kind().status().value());
        if (expected == ApiErrorKind.CONFLICT) assertEquals(409, error.kind().status().value());
    }

    private String token(UUID userId) {
        return sessions.issue(new SessionRegistry.Identity(userId, scope.organizationId())).token();
    }

    private FindingService service(Role role, Set<UUID> engagementGrants) {
        var principal = new Principal(scope.organizationId(), role, Set.of(scope.clientId()), engagementGrants);
        return new FindingService(new TenantGuard(sessions, ignored -> principal), findings);
    }
}
