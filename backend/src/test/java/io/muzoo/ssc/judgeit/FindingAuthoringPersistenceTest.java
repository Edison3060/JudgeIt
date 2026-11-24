package io.muzoo.ssc.judgeit;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.Finding.DraftText;
import io.muzoo.ssc.judgeit.ingest.LegacyPLogItParser;
import io.muzoo.ssc.judgeit.repository.FindingRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class FindingAuthoringPersistenceTest {
    private static final DraftText DRAFT = new DraftText("Synthetic finding", "Synthetic description",
            "Synthetic impact", "Synthetic remediation");

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;
    private String schema;
    private TrustedScope scope;
    private ImportRepository imports;
    private FindingRepository findings;
    private UUID source;
    private UUID actor;

    @BeforeEach
    void prepareDisposableDatabase() throws Exception {
        assumeTrue("true".equals(System.getenv("JUDGEIT_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/judgeit_ci", System.getenv("SPRING_DATASOURCE_URL"));
        schema = "judgeit_ci_" + UUID.randomUUID().toString().replace("-", "");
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
        var fixture = Path.of("fixtures", "plogit-multilog.json");
        var staged = new LegacyPLogItParser().stage(
                Files.readAllBytes(Files.exists(fixture) ? fixture : Path.of("..").resolve(fixture)));
        imports.record(scope, staged);
        source = staged.logs().getFirst().sourceLogId();
        actor = UUID.randomUUID();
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
}
