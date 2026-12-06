package io.muzoo.ssc.rescore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.ImportService;
import io.muzoo.ssc.rescore.web.EvidenceController;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import tools.jackson.databind.json.JsonMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class ImportJournalPositiveTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void requireDisposableGitHubPostgres() {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
    }

    String schema() {
        String name = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource).schemas(name).defaultSchema(name)
                .createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07")
                .load();
        assertEquals(3, flyway.migrate().migrationsExecuted);
        assertEquals(0, flyway.migrate().migrationsExecuted);
        return name;
    }

    TrustedScope scope(String schema) {
        UUID org = UUID.randomUUID(), client = UUID.randomUUID(), engagement = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", org);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", org, client);
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)",
                org, client, engagement);
        return new TrustedScope(org, client, engagement, "research-synthetic");
    }

    static byte[] fixture() throws Exception {
        Path root = Path.of("fixtures", "research-multilog.json");
        return Files.readAllBytes(Files.exists(root) ? root
                : Path.of("..", "fixtures", "research-multilog.json"));
    }

    @Test
    void readReturnsOriginalFieldsAndFirstImportProvenance() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        var parser = new LegacyResearchParser();
        var repository = new ImportRepository(dataSource, schema);
        byte[] original = fixture();
        var staged = parser.stage(original);
        var receipt = repository.record(scope, staged);

        var sessions = new SessionRegistry(Clock.systemUTC(), Duration.ofMinutes(5));
        String token = sessions.issue(new SessionRegistry.Identity(UUID.randomUUID(),
                scope.organizationId())).token();
        var principal = new Principal(scope.organizationId(), Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId()));
        var controller = new EvidenceController(new TenantGuard(sessions, ignored -> principal), repository);

        for (var log : staged.logs()) {
            var expected = JsonMapper.builder().build().readTree(log.rawLogJson());
            var actual = controller.detail(scope, token, log.sourceLogId());
            assertEquals(log.sourceLogId(), actual.sourceLogId());
            assertEquals(expected.path("createdAt").asText(), actual.createdAt());
            assertEquals(expected.path("title").asText(), actual.title());
            assertEquals(expected.path("target").asText(null), actual.target());
            assertEquals(expected.path("description").asText(null), actual.description());
            assertEquals(expected.path("result").asText(null), actual.result());
            assertEquals(expected.path("codeBlock").asText(null), actual.codeBlock());
            assertEquals(expected.path("codeLanguage").asText(null), actual.codeLanguage());
            assertEquals(log.reviewState(), actual.reviewState());
            assertEquals(log.attachmentFilenames(), actual.attachmentFilenames());
            assertEquals(receipt.batchId(), actual.provenance().firstBatchId());
            assertEquals(scope.issuerNamespace(), actual.provenance().issuerNamespace());
            assertEquals("42", actual.provenance().sourceEngagementId());
            assertEquals(staged.fileSha256(), actual.provenance().fileSha256());
            assertEquals(log.logSha256(), actual.provenance().logSha256());
        }
    }

    @Test
    void rejectsForeignReadsAndKeepsEvidenceUnchangedWhenFindingIsEdited() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        TrustedScope foreign = scope(schema);
        var repository = new ImportRepository(dataSource, schema);
        var stage = new LegacyResearchParser().stage(fixture());
        repository.record(scope, stage);
        UUID sourceId = stage.logs().getFirst().sourceLogId();

        var sessions = new SessionRegistry(Clock.systemUTC(), Duration.ofMinutes(5));
        String token = sessions.issue(new SessionRegistry.Identity(UUID.randomUUID(),
                scope.organizationId())).token();
        var principal = new Principal(scope.organizationId(), Role.AUDITOR,
                Set.of(scope.clientId()), Set.of(scope.engagementId()));
        var controller = new EvidenceController(new TenantGuard(sessions, ignored -> principal), repository);
        var source = controller.detail(scope, token, sourceId);

        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> controller.detail(foreign, token, sourceId)).getMessage());
        var otherIssuer = new TrustedScope(scope.organizationId(), scope.clientId(),
                scope.engagementId(), "other-synthetic");
        assertEquals(ApiErrorKind.NOT_FOUND, assertThrows(ApiException.class,
                () -> controller.detail(otherIssuer, token, sourceId)).kind());
        assertEquals(ApiErrorKind.NOT_FOUND, assertThrows(ApiException.class,
                () -> controller.detail(scope, token, UUID.randomUUID())).kind());
        assertThrows(UnsupportedOperationException.class, () -> source.attachmentFilenames().clear());

        UUID findingId = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_findings VALUES (?, ?, ?, ?)",
                scope.organizationId(), scope.clientId(), findingId, "Original judgment");
        jdbc.update("INSERT INTO " + schema + ".ci_finding_source_links VALUES (?, ?, ?, ?, ?, ?)",
                scope.organizationId(), scope.clientId(), findingId, scope.engagementId(),
                scope.issuerNamespace(), sourceId);
        assertEquals(1, jdbc.update("UPDATE " + schema + ".ci_findings SET title=?"
                + " WHERE organization_id=? AND client_id=? AND finding_id=?",
                "Edited judgment", scope.organizationId(), scope.clientId(), findingId));
        assertEquals(source, controller.detail(scope, token, sourceId));
    }

    @Test
    void sameSyntheticExportTwicePersistsOneBatchTwoSourceLogsAndOriginalUuids() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        ImportService service = new ImportService(new LegacyResearchParser(),
                new ImportRepository(dataSource, schema));

        var first = service.importOffline(fixture(), scope);
        var repeated = service.importOffline(fixture(), scope);

        assertEquals(first.batchId(), repeated.batchId());
        assertEquals(2, first.newSourceLogs());
        assertEquals(0, first.reusedSourceLogs());
        assertEquals(2, first.unknownOmittedLogs());
        assertFalse(first.repeatedFile());
        assertEquals(0, repeated.newSourceLogs());
        assertEquals(2, repeated.reusedSourceLogs());
        assertEquals(2, repeated.unknownOmittedLogs());
        assertTrue(repeated.repeatedFile());
        assertEquals(1L, count(schema, "ci_import_batches"));
        assertEquals(2L, count(schema, "ci_source_logs"));
        assertEquals(2L, count(schema, "ci_import_source_digests"));
        assertEquals(2L, count(schema, "ci_import_batch_sources"));
        assertEquals(3L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".flyway_schema_history WHERE success AND version IN ('1','2','3')",
                Long.class));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_source_logs WHERE organization_id=? AND client_id=? AND engagement_id=?"
                + " AND issuer_namespace=? AND source_log_id=?",
                Long.class, scope.organizationId(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace(), UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100")));
        assertEquals("APPROVED", jdbc.queryForObject("SELECT raw_log->>'reviewState' FROM "
                + schema + ".ci_source_logs WHERE source_log_id=?",
                String.class, UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100")));
        assertEquals("RESEARCH", jdbc.queryForObject("SELECT source_app FROM "
                + schema + ".ci_import_batches WHERE batch_id=?", String.class, first.batchId()));
        assertEquals(42L, jdbc.queryForObject("SELECT source_engagement_id FROM "
                + schema + ".ci_import_batches WHERE batch_id=?", Long.class, first.batchId()));
    }

    @Test
    void anotherExportTimestampReusesUnchangedSourcesWithoutOverwritingThem() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        ImportService service = new ImportService(new LegacyResearchParser(),
                new ImportRepository(dataSource, schema));

        var first = service.importOffline(fixture(), scope);
        String changedEnvelope = new String(fixture(), java.nio.charset.StandardCharsets.UTF_8)
                .replace("2026-11-06T11:00:00Z", "2026-11-06T12:00:00Z");
        var otherBatch = service.importOffline(
                changedEnvelope.getBytes(java.nio.charset.StandardCharsets.UTF_8), scope);
        assertFalse(first.batchId().equals(otherBatch.batchId()));
        assertEquals(0, otherBatch.newSourceLogs());
        assertEquals(2, otherBatch.reusedSourceLogs());
        assertFalse(otherBatch.repeatedFile());
        assertEquals(2L, count(schema, "ci_import_batches"));
        assertEquals(2L, count(schema, "ci_source_logs"));
        assertEquals(2L, count(schema, "ci_import_source_digests"));
        assertEquals(4L, count(schema, "ci_import_batch_sources"));
    }

    private long count(String schema, String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + "." + table, Long.class);
    }
}
