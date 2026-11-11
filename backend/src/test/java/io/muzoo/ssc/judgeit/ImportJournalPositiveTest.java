package io.muzoo.ssc.judgeit;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.ingest.LegacyPLogItParser;
import io.muzoo.ssc.judgeit.repository.ImportRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.service.ImportService;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class ImportJournalPositiveTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void requireDisposableGitHubPostgres() {
        assumeTrue("true".equals(System.getenv("JUDGEIT_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/judgeit_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
    }

    String schema() {
        String name = "judgeit_ci_" + UUID.randomUUID().toString().replace("-", "");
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
        return new TrustedScope(org, client, engagement, "plogit-synthetic");
    }

    static byte[] fixture() throws Exception {
        Path root = Path.of("fixtures", "plogit-multilog.json");
        return Files.readAllBytes(Files.exists(root) ? root
                : Path.of("..", "fixtures", "plogit-multilog.json"));
    }

    @Test
    void sameSyntheticExportTwicePersistsOneBatchTwoSourceLogsAndOriginalUuids() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        ImportService service = new ImportService(new LegacyPLogItParser(),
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
        assertEquals("PLOGIT", jdbc.queryForObject("SELECT source_app FROM "
                + schema + ".ci_import_batches WHERE batch_id=?", String.class, first.batchId()));
        assertEquals(42L, jdbc.queryForObject("SELECT source_engagement_id FROM "
                + schema + ".ci_import_batches WHERE batch_id=?", Long.class, first.batchId()));
    }

    @Test
    void anotherExportTimestampReusesUnchangedSourcesWithoutOverwritingThem() throws Exception {
        String schema = schema();
        TrustedScope scope = scope(schema);
        ImportService service = new ImportService(new LegacyPLogItParser(),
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
