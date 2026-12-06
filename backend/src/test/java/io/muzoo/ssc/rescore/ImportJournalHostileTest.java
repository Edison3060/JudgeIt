package io.muzoo.ssc.rescore;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.ImportConflict;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.service.ImportService;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class ImportJournalHostileTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void gateOnDisposablePostgresOnly() {
        assumeTrue("true".equals(System.getenv("RESCORE_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/rescore_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
    }

    String schema() {
        String name = "rescore_ci_" + UUID.randomUUID().toString().replace("-", "");
        assertEquals(3, Flyway.configure().dataSource(dataSource)
                .schemas(name).defaultSchema(name).createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session07").load().migrate().migrationsExecuted);
        return name;
    }

    TrustedScope newScope(String schema, String issuer) {
        UUID org = UUID.randomUUID(), client = UUID.randomUUID(), engagement = UUID.randomUUID();
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", org);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", org, client);
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)",
                org, client, engagement);
        return new TrustedScope(org, client, engagement, issuer);
    }

    ImportService service(String schema) {
        return new ImportService(new LegacyResearchParser(), new ImportRepository(dataSource, schema));
    }

    static byte[] fixture() throws Exception {
        Path root = Path.of("fixtures", "research-multilog.json");
        return Files.readAllBytes(Files.exists(root) ? root
                : Path.of("..", "fixtures", "research-multilog.json"));
    }

    long count(String schema, String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + "." + table, Long.class);
    }

    @Test
    void identicalBytesReplayedToDifferentTrustedScopeAreRejectedWithoutMetadataDisclosure() throws Exception {
        String schema = schema();
        TrustedScope first = newScope(schema, "issuer-test-a");
        TrustedScope second = newScope(schema, "issuer-test-b");
        ImportService svc = service(schema);
        svc.importOffline(fixture(), first);
        ImportConflict rejected = assertThrows(ImportConflict.class,
                () -> svc.importOffline(fixture(), second));
        assertEquals("IMPORT_SCOPE_CONFLICT", rejected.code());
        assertEquals(rejected.code(), rejected.getMessage());
        assertEquals(1L, count(schema, "ci_import_batches"));
        assertEquals(2L, count(schema, "ci_source_logs"));
        assertEquals(2L, count(schema, "ci_import_batch_sources"));
    }

    @Test
    void changedContentForExistingSourceUuidRollsBackNewBatchAndLeavesOriginalUntouched() throws Exception {
        String schema = schema();
        TrustedScope scope = newScope(schema, "issuer-test");
        ImportService svc = service(schema);
        byte[] original = fixture();
        var first = svc.importOffline(original, scope);
        String tampered = new String(original, StandardCharsets.UTF_8)
                .replace("Synthetic auditor", "Different actor");
        ImportConflict rejected = assertThrows(ImportConflict.class,
                () -> svc.importOffline(tampered.getBytes(StandardCharsets.UTF_8), scope));
        assertEquals("IMPORT_CONTENT_CONFLICT", rejected.code());
        assertEquals(1L, count(schema, "ci_import_batches"));
        assertEquals(2L, count(schema, "ci_import_source_digests"));
        assertEquals(2L, count(schema, "ci_source_logs"));
        assertEquals(2L, count(schema, "ci_import_batch_sources"));
        assertTrue(jdbc.queryForObject("SELECT raw_log::text FROM " + schema
                + ".ci_source_logs WHERE source_log_id=?",
                String.class, UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100"))
                .contains("Synthetic auditor"));
        assertEquals(first.batchId(), svc.importOffline(original, scope).batchId());
    }

    @Test
    void sourceAndJournalTablesRejectDirectMutationAndUnsafeSchema() throws Exception {
        String schema = schema();
        TrustedScope scope = newScope(schema, "issuer-test");
        var first = service(schema).importOffline(fixture(), scope);
        assertThrows(IllegalArgumentException.class,
                () -> new ImportRepository(dataSource, "public;DROP TABLE ci_source_logs"));
        assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE " + schema
                + ".ci_source_logs SET file_sha256=? WHERE source_log_id=?",
                "b".repeat(64), UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100")));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM "
                + schema + ".ci_import_batches WHERE batch_id=?", first.batchId()));
        assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE "
                + schema + ".ci_import_source_digests SET log_sha256=?",
                "a".repeat(64)));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM "
                + schema + ".ci_import_batch_sources WHERE batch_id=?", first.batchId()));
        assertEquals(1L, count(schema, "ci_import_batches"));
        assertEquals(2L, count(schema, "ci_source_logs"));
        assertEquals(2L, count(schema, "ci_import_source_digests"));
        assertEquals(2L, count(schema, "ci_import_batch_sources"));
    }

    @Test
    void parallelDuplicateImportCreatesAtMostOneBatchAndSafeRetry() throws Exception {
        String schema = schema();
        TrustedScope scope = newScope(schema, "issuer-test");
        ImportService svc = service(schema);
        byte[] file = fixture();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<String> importAttempt = () -> {
                start.await();
                try {
                    return svc.importOffline(file, scope).repeatedFile() ? "REPEATED" : "CREATED";
                } catch (ImportConflict conflict) {
                    return conflict.code();
                }
            };
            Future<String> a = pool.submit(importAttempt);
            Future<String> b = pool.submit(importAttempt);
            start.countDown();
            String resultA = a.get(30, TimeUnit.SECONDS);
            String resultB = b.get(30, TimeUnit.SECONDS);
            assertTrue(resultA.equals("CREATED") || resultB.equals("CREATED"));
            assertFalse(resultA.equals("CREATED") && resultB.equals("CREATED"));
            assertTrue(resultA.equals("REPEATED")
                    || resultB.equals("REPEATED")
                    || resultA.equals("IMPORT_CONCURRENT_OR_CONSTRAINT_REJECTED")
                    || resultB.equals("IMPORT_CONCURRENT_OR_CONSTRAINT_REJECTED"));
            assertEquals(1L, count(schema, "ci_import_batches"));
            assertEquals(2L, count(schema, "ci_source_logs"));
            assertEquals(2L, count(schema, "ci_import_batch_sources"));
            assertTrue(svc.importOffline(file, scope).repeatedFile());
        } finally {
            pool.shutdownNow();
        }
    }
}
