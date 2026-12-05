package io.muzoo.ssc.judgeit;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class FlywayBootstrapTest {
    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Flyway flyway;

    @Test
    void freshPostgresHasExactlyOneVersionedMarkerAndIndex() {
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM judgeit_bootstrap", Long.class));
        assertEquals(1, jdbc.queryForObject(
                "SELECT schema_revision FROM judgeit_bootstrap WHERE marker_id = 1", Integer.class));
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success", Long.class));
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM pg_indexes WHERE schemaname = current_schema() AND tablename = 'judgeit_bootstrap' AND indexname = 'judgeit_bootstrap_pkey'",
                Long.class));
    }

    @Test
    void repeatedMigrationIsNoopAndPreservesExistingRow() {
        MigrateResult repeated = flyway.migrate();
        assertEquals(0, repeated.migrationsExecuted);
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM judgeit_bootstrap", Long.class));
        assertEquals(1L, jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success", Long.class));
    }
}
