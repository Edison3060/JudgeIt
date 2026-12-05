package io.muzoo.ssc.judgeit;

import java.util.UUID;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class FlywayFailureTest {
    @Autowired
    DataSource dataSource;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void onlyOperateInExplicitDisposableCiDatabase() {
        assumeTrue("true".equals(System.getenv("JUDGEIT_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/judgeit_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
    }

    private String newSchemaName() {
        return "judgeit_ci_" + UUID.randomUUID().toString().replace("-", "");
    }

    private Flyway flywayFor(String schema, String... locations) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .createSchemas(true)
                .locations(locations)
                .load();
    }

    private long markerCount(String schema) {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + ".judgeit_bootstrap", Long.class);
    }

    @Test
    void rejectsUnknownRevisionAndTamperedChecksumWithoutLosingMarker() {
        String schema = newSchemaName();
        Flyway flyway = flywayFor(schema, "classpath:db/migration");
        assertEquals(1, flyway.migrate().migrationsExecuted);
        assertEquals(1L, markerCount(schema));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "UPDATE " + schema + ".judgeit_bootstrap SET schema_revision = 99 WHERE marker_id = 1"));
        assertEquals(1, jdbc.queryForObject(
                "SELECT schema_revision FROM " + schema + ".judgeit_bootstrap WHERE marker_id = 1",
                Integer.class));
        assertEquals(1, jdbc.update(
                "UPDATE " + schema + ".flyway_schema_history SET checksum = checksum + 1 WHERE version = '1'"));
        assertThrows(RuntimeException.class, flyway::validate);
        assertThrows(RuntimeException.class, flyway::migrate);
        assertEquals(1L, markerCount(schema));
    }

    @Test
    void failedVersionTwoMigrationRollsBackItsDdlAndKeepsVersionOne() {
        String schema = newSchemaName();
        Flyway baseline = flywayFor(schema, "classpath:db/migration");
        assertEquals(1, baseline.migrate().migrationsExecuted);
        Flyway invalid = flywayFor(schema,
                "classpath:db/migration", "classpath:db/migration-failing");
        assertThrows(RuntimeException.class, invalid::migrate);
        assertEquals(1L, markerCount(schema));
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM " + schema
                + ".flyway_schema_history WHERE version = '1' AND success", Long.class));
        assertEquals(0L, jdbc.queryForObject(
                "SELECT count(*) FROM pg_tables WHERE schemaname = ? AND tablename = 'failed_migration_probe'",
                Long.class, schema));
    }
}
