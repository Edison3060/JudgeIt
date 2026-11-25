package io.muzoo.ssc.judgeit.sla;

import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class SlaPolicyPersistenceTest {
    private static final Instant EFFECTIVE = Instant.parse("2026-01-01T00:00:00Z");
    private final UUID organization = UUID.randomUUID();
    private final UUID client = UUID.randomUUID();

    private JdbcTemplate jdbc;
    private String schema;
    private SlaPolicyStore policies;

    @BeforeEach
    void prepareDisposableSchema() {
        assumeTrue("true".equals(System.getenv("JUDGEIT_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/judgeit_ci", System.getenv("SPRING_DATASOURCE_URL"));
        var dataSource = new DriverManagerDataSource(System.getenv("SPRING_DATASOURCE_URL"),
                System.getenv("SPRING_DATASOURCE_USERNAME"), System.getenv("SPRING_DATASOURCE_PASSWORD"));
        jdbc = new JdbcTemplate(dataSource);
        schema = "judgeit_ci_" + UUID.randomUUID().toString().replace("-", "");
        Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional").load().migrate();
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", organization);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", organization, client);
        var migration = Flyway.configure().dataSource(dataSource).schemas(schema).defaultSchema(schema)
                .locations("classpath:db/migration", "classpath:db/migration-provisional",
                        "classpath:db/migration-session15-sla").load();
        assertEquals(1, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
        policies = new SlaPolicyStore(jdbc, schema);
    }

    @AfterEach
    void dropDisposableSchema() {
        if (schema != null) {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    @Test
    void exactVersionsRoundTripWithoutReplacingEarlierPolicy() {
        var first = elapsed(1, "America/New_York");
        var second = new SlaPolicy(key(2), EFFECTIVE, SlaPolicy.EventKind.FINALIZED, Level.HIGH,
                SlaPolicy.TimeBasis.BUSINESS_DAYS, SlaPolicy.parseZone("America/New_York"), 3,
                Set.of(LocalDate.parse("2026-11-26"), LocalDate.parse("2026-11-27")));
        policies.insert(first);
        policies.insert(second);
        assertEquals(first, policies.require(key(1)));
        assertEquals(second, policies.require(key(2)));
        assertEquals(2, countPolicies());
    }

    private SlaPolicy.Key key(int version) {
        return new SlaPolicy.Key(organization, client, version);
    }

    private SlaPolicy elapsed(int version, String zone) {
        return new SlaPolicy(key(version), EFFECTIVE, SlaPolicy.EventKind.FINALIZED, Level.HIGH,
                SlaPolicy.TimeBasis.ELAPSED, SlaPolicy.parseZone(zone), 2, Set.of());
    }

    private int countPolicies() {
        return jdbc.queryForObject("SELECT count(*) FROM " + schema + ".ci_sla_policy_versions", Integer.class);
    }
}
