package io.muzoo.ssc.rescore;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionMutationGate;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.ImportAuditService;
import io.muzoo.ssc.rescore.service.ImportAuditService.SourceReference;
import io.muzoo.ssc.rescore.web.EvidenceController;
import io.muzoo.ssc.rescore.web.ImportController;
import io.muzoo.ssc.rescore.web.ImportController.ServerTarget;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class ImportUploadTest {
    private static final UUID FIRST = UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100");
    private static final UUID SECOND = UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21101");
    private static final String MEDIA_TYPE = "application/octet-stream";
    private static final Instant NOW = Instant.parse("2026-11-22T06:56:00.123456Z");
    private static final String FILENAME = "sample-evidence.json";

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    String schema;
    TrustedScope scope;
    ServerTarget target;
    String session;
    String csrf;
    ImportController controller;
    SessionRegistry sessions;
    SessionMutationGate gate;
    Principal principal;
    UUID actor;

    @BeforeEach
    void prepareIsolatedUpload() {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
        schema = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        assertEquals(4, Flyway.configure().dataSource(dataSource)
                .schemas(schema).defaultSchema(schema).createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07", "classpath:db/migration-session08").load().migrate().migrationsExecuted);
        UUID org = UUID.randomUUID(), client = UUID.randomUUID(), engagement = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", org);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", org, client);
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)", org, client, engagement);
        scope = new TrustedScope(org, client, engagement, "research-synthetic");
        target = new ServerTarget(scope, 42L);
        actor = UUID.randomUUID();
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        sessions = new SessionRegistry(clock, Duration.ofMinutes(5));
        gate = new SessionMutationGate(sessions, clock);
        session = sessions.issue(new SessionRegistry.Identity(actor, org)).token();
        csrf = gate.csrfToken(session);
        principal = new Principal(org, Role.AUDITOR, Set.of(client), Set.of(engagement));
        var guard = new TenantGuard(sessions, userId -> actor.equals(userId) ? principal : null);
        controller = new ImportController(guard, gate, new ImportAuditService(
                new LegacyResearchParser(), new ImportRepository(dataSource, schema), clock));
    }

    @Test
    void scopedAuditorReceivesBatchCountsAndOriginalReadOnlyReferences() throws Exception {
        byte[] file = ImportJournalPositiveTest.fixture();
        var receipt = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                file.length, new ByteArrayInputStream(file));

        assertEquals("42", receipt.sourceEngagementId());
        assertEquals(2, receipt.counts().newSourceLogs());
        assertEquals(0, receipt.counts().reusedSourceLogs());
        assertEquals(2, receipt.counts().unknownOmittedLogs());
        assertEquals(List.of(new SourceReference(FIRST, true), new SourceReference(SECOND, false)),
                receipt.sources());
        assertEquals(1L, count("ci_import_batches"));
        assertEquals(2L, count("ci_import_batch_sources"));
        assertEquals(List.of(FIRST, SECOND), jdbc.query("SELECT source_log_id FROM "
                + schema + ".ci_import_batch_sources WHERE batch_id=? ORDER BY source_log_id",
                (rs, row) -> rs.getObject(1, UUID.class), receipt.counts().batchId()));
    }

    @Test
    void repeatedUploadPreservesProvenanceAndRecordsBothAuthenticatedAttempts() throws Exception {
        byte[] file = ImportJournalPositiveTest.fixture();
        var first = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                file.length, new ByteArrayInputStream(file));
        var repeated = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                file.length, new ByteArrayInputStream(file));
        assertEquals(first.counts().batchId(), repeated.counts().batchId());
        assertEquals(0, repeated.counts().newSourceLogs());
        assertEquals(2, repeated.counts().reusedSourceLogs());
        assertEquals(2, repeated.counts().unknownOmittedLogs());
        assertTrue(repeated.counts().repeatedFile());
        assertEquals(first.sources(), repeated.sources());
        assertNotEquals(first.audit().eventId(), repeated.audit().eventId());
        assertEquals(actor, first.audit().actorId());
        assertEquals(NOW.toString(), first.audit().attemptedAt());
        assertEquals(1L, count("ci_import_batches"));
        assertEquals(2L, count("ci_source_logs"));
        assertEquals(2L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_import_attempts WHERE batch_id=? AND actor_id=? AND attempted_at=?",
                Long.class, first.counts().batchId(), actor, OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC)));
        assertEquals(2, jdbc.queryForObject("SELECT reused_count FROM " + schema
                + ".ci_import_attempts WHERE event_id=? AND repeated_file",
                Integer.class, repeated.audit().eventId()));
    }

    @Test
    void unsafeRequestsAreRejectedBeforeReadingOrWriting() {
        InputStream unreadable = new InputStream() {
            @Override
            public int read() {
                throw new AssertionError("REQUEST_BODY_WAS_READ");
            }
        };

        for (String unsafe : List.of("../evidence.json", "upload.js", "upload.js.json",
                "a".repeat(116) + ".json")) {
            var rejected = assertThrows(IllegalArgumentException.class, () ->
                    controller.upload(target, session, csrf, unsafe, MEDIA_TYPE, 1, unreadable));
            assertEquals("INVALID_UPLOAD_FILENAME", rejected.getMessage());
        }
        assertEquals("PAYLOAD_TOO_LARGE", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                        LegacyResearchParser.MAX_BYTES + 1L, unreadable)).getMessage());
        assertEquals("CSRF_INVALID", assertThrows(SecurityException.class, () ->
                controller.upload(target, session, "invalid", FILENAME, MEDIA_TYPE, 1, unreadable))
                .getMessage());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class, () ->
                controller.upload(target, "invalid", csrf, FILENAME, MEDIA_TYPE, 1, unreadable))
                .getMessage());
        principal = new Principal(scope.organizationId(), Role.VIEWER, Set.of(scope.clientId()),
                Set.of(scope.engagementId()));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE, 1, unreadable))
                .getMessage());
        assertNothingPersisted();
    }

    @Test
    void malformedPayloadsAndWrongProducerLeaveNoJournalRows() throws Exception {
        byte[] file = ImportJournalPositiveTest.fixture();
        assertEquals("SOURCE_ENGAGEMENT_MISMATCH", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(new ServerTarget(scope, 99L), session, csrf, FILENAME, MEDIA_TYPE,
                        file.length, new ByteArrayInputStream(file))).getMessage());
        byte[] nested = ("[".repeat(40) + "0" + "]".repeat(40)).getBytes(StandardCharsets.UTF_8);
        assertEquals("INVALID_JSON", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                        nested.length, new ByteArrayInputStream(nested))).getMessage());
        assertEquals("PAYLOAD_TOO_LARGE", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE, -1,
                        new ByteArrayInputStream(new byte[SessionMutationGate.MAX_UPLOAD_BYTES + 1])))
                .getMessage());
        byte[] trailing = (new String(file, StandardCharsets.UTF_8) + "{}").getBytes(StandardCharsets.UTF_8);
        assertEquals("INVALID_JSON", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                        trailing.length, new ByteArrayInputStream(trailing))).getMessage());
        assertNothingPersisted();
    }

    @Test
    void auditConstraintFailureRollsBackNewBatchSourceAndLinks() throws Exception {
        byte[] file = ImportJournalPositiveTest.fixture();
        var first = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                file.length, new ByteArrayInputStream(file));
        jdbc.execute("ALTER TABLE " + schema
                + ".ci_import_attempts ADD CONSTRAINT ci_test_reject_one_new CHECK (new_count <> 1)");
        UUID additional = UUID.randomUUID();
        byte[] nextFile = new String(file, StandardCharsets.UTF_8)
                .replace(FIRST.toString(), additional.toString()).getBytes(StandardCharsets.UTF_8);
        var failure = assertThrows(ImportRepository.ImportConflict.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                        nextFile.length, new ByteArrayInputStream(nextFile)));
        assertEquals("IMPORT_CONCURRENT_OR_CONSTRAINT_REJECTED", failure.getMessage());
        assertEquals(1L, count("ci_import_batches"));
        assertEquals(2L, count("ci_source_logs"));
        assertEquals(2L, count("ci_import_source_digests"));
        assertEquals(2L, count("ci_import_batch_sources"));
        assertEquals(1L, count("ci_import_attempts"));
        assertEquals(0L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_source_logs WHERE source_log_id=?", Long.class, additional));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM " + schema
                + ".ci_import_attempts WHERE event_id=?", first.audit().eventId()));
        assertEquals(1L, count("ci_import_attempts"));
    }

    @Test
    void lengthlessUploadAtCapPreservesTheExactFileDigestAndSourceIds() throws Exception {
        byte[] fixture = ImportJournalPositiveTest.fixture();
        byte[] file = java.util.Arrays.copyOf(fixture, LegacyResearchParser.MAX_BYTES);
        java.util.Arrays.fill(file, fixture.length, file.length, (byte) ' ');
        String digest = java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(file));

        var first = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                -1, new ByteArrayInputStream(file));
        for (int i = 0; i < 2; i++) {
            var replay = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                    -1, new ByteArrayInputStream(file));
            assertEquals(first.counts().batchId(), replay.counts().batchId());
            assertTrue(replay.counts().repeatedFile());
            assertEquals(first.sources(), replay.sources());
        }
        assertEquals(List.of(FIRST, SECOND),
                first.sources().stream().map(SourceReference::sourceLogId).toList());
        assertEquals(digest, jdbc.queryForObject("SELECT file_sha256 FROM " + schema
                + ".ci_import_batches WHERE batch_id=?", String.class, first.counts().batchId()));
        assertEquals(1L, count("ci_import_batches"));
        assertEquals(2L, count("ci_source_logs"));
        assertEquals(3L, count("ci_import_attempts"));
    }

    @Test
    void lengthlessUploadStopsAtOneByteOverImportCapBeforePersistence() {
        int cap = LegacyResearchParser.MAX_BYTES;
        var input = new ByteArrayInputStream(new byte[cap + 32]);

        assertEquals("PAYLOAD_TOO_LARGE", assertThrows(IllegalArgumentException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE, -1, input))
                .getMessage());
        assertEquals(31, input.available());
        assertNothingPersisted();
    }

    @Test
    void foreignReadMissingCsrfAndRateLimitLeaveExistingImportIntact() throws Exception {
        byte[] file = ImportJournalPositiveTest.fixture();
        var first = controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE,
                file.length, new ByteArrayInputStream(file));
        var evidence = new EvidenceController(
                new TenantGuard(sessions, userId -> actor.equals(userId) ? principal : null),
                new ImportRepository(dataSource, schema));
        assertEquals(FIRST, evidence.detail(scope, session, FIRST).sourceLogId());
        var foreign = new TrustedScope(UUID.randomUUID(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class, () ->
                evidence.detail(foreign, session, FIRST)).getMessage());

        var noCsrf = new ByteArrayInputStream(file);
        assertEquals("CSRF_INVALID", assertThrows(SecurityException.class, () ->
                controller.upload(target, session, null, FILENAME, MEDIA_TYPE, file.length, noCsrf))
                .getMessage());
        assertEquals(file.length, noCsrf.available());
        assertEquals(1L, count("ci_import_attempts"));

        for (int attempt = 2; attempt < SessionMutationGate.MAX_ATTEMPTS_PER_MINUTE; attempt++) {
            assertEquals(first.counts().batchId(), controller.upload(target, session, csrf,
                    FILENAME, MEDIA_TYPE, file.length, new ByteArrayInputStream(file)).counts().batchId());
        }
        var rateLimited = new ByteArrayInputStream(file);
        assertEquals("RATE_LIMITED", assertThrows(SecurityException.class, () ->
                controller.upload(target, session, csrf, FILENAME, MEDIA_TYPE, file.length, rateLimited))
                .getMessage());
        assertEquals(file.length, rateLimited.available());
        assertEquals(1L, count("ci_import_batches"));
        assertEquals(2L, count("ci_source_logs"));
        assertEquals(SessionMutationGate.MAX_ATTEMPTS_PER_MINUTE - 1L, count("ci_import_attempts"));
        assertEquals(FIRST, evidence.detail(scope, session, FIRST).sourceLogId());
    }

    private void assertNothingPersisted() {
        assertEquals(0L, count("ci_import_batches"));
        assertEquals(0L, count("ci_source_logs"));
        assertEquals(0L, count("ci_import_batch_sources"));
        assertEquals(0L, count("ci_import_attempts"));
    }

    long count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + "." + table, Long.class);
    }
}
