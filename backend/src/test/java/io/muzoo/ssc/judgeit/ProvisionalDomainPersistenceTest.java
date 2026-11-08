package io.muzoo.ssc.judgeit;

import java.util.UUID;

import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest
class ProvisionalDomainPersistenceTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void assertDisposableDatabaseOnly() {
        assumeTrue("true".equals(System.getenv("JUDGEIT_EPHEMERAL_SCHEMA_TESTS")));
        assertEquals("true", System.getenv("GITHUB_ACTIONS"));
        assertEquals("jdbc:postgresql://127.0.0.1:5432/judgeit_ci",
                System.getenv("SPRING_DATASOURCE_URL"));
    }

    String freshSchema() {
        String schema = "judgeit_ci_" + UUID.randomUUID().toString().replace("-", "");
        Flyway migration = Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema).defaultSchema(schema)
                .createSchemas(true)
                .locations("classpath:db/migration", "classpath:db/migration-provisional")
                .load();
        assertEquals(2, migration.migrate().migrationsExecuted);
        assertEquals(0, migration.migrate().migrationsExecuted);
        return schema;
    }

    void insertOrganizationClient(String schema, UUID org, UUID client) {
        jdbc.update("INSERT INTO " + schema + ".ci_organizations VALUES (?)", org);
        jdbc.update("INSERT INTO " + schema + ".ci_clients VALUES (?, ?)", org, client);
    }

    void insertEngagement(String schema, UUID org, UUID client, UUID engagement) {
        jdbc.update("INSERT INTO " + schema + ".ci_engagements VALUES (?, ?, ?)", org, client, engagement);
    }

    void insertSource(String schema, SourceLogIdentity source) {
        jdbc.update("INSERT INTO " + schema
                        + ".ci_source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id, raw_log, file_sha256)"
                        + " VALUES (?, ?, ?, ?, ?, ?::jsonb, ?)",
                source.organizationId(), source.clientId(), source.engagementId(),
                source.issuerNamespace(), source.sourceLogId(), "{\"reviewState\":\"APPROVED\"}", "a".repeat(64));
    }

    void insertFinding(String schema, FindingIdentity finding) {
        jdbc.update("INSERT INTO " + schema + ".ci_findings VALUES (?, ?, ?, ?)",
                finding.organizationId(), finding.clientId(), finding.findingId(), "Synthetic finding");
    }

    void insertLink(String schema, FindingSourceLink link) {
        SourceLogIdentity source = link.source();
        FindingIdentity finding = link.finding();
        jdbc.update("INSERT INTO " + schema + ".ci_finding_source_links VALUES (?, ?, ?, ?, ?, ?)",
                finding.organizationId(), finding.clientId(), finding.findingId(),
                source.engagementId(), source.issuerNamespace(), source.sourceLogId());
    }

    @Test
    void reQueryUnmodifiedSourceAndIndependentFindingIdentifiersAcrossEngagements() {
        String schema = freshSchema();
        UUID org = UUID.randomUUID(), client = UUID.randomUUID();
        UUID engagementA = UUID.randomUUID(), engagementB = UUID.randomUUID();
        UUID sourceA = UUID.randomUUID(), sourceB = UUID.randomUUID(), findingId = UUID.randomUUID();
        insertOrganizationClient(schema, org, client);
        insertEngagement(schema, org, client, engagementA);
        insertEngagement(schema, org, client, engagementB);

        SourceLogIdentity a = new SourceLogIdentity(org, client, engagementA, "test-issuer", sourceA);
        SourceLogIdentity b = new SourceLogIdentity(org, client, engagementB, "test-issuer", sourceB);
        FindingIdentity finding = new FindingIdentity(org, client, findingId);
        assertNotEquals(sourceA, findingId);
        insertSource(schema, a);
        insertSource(schema, b);
        insertFinding(schema, finding);
        insertLink(schema, new FindingSourceLink(finding, a));
        insertLink(schema, new FindingSourceLink(finding, b));

        assertEquals(2L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_finding_source_links WHERE organization_id=? AND client_id=? AND finding_id=?",
                Long.class, org, client, findingId));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_source_logs WHERE source_log_id=? AND engagement_id=? AND issuer_namespace=?",
                Long.class, sourceA, engagementA, "test-issuer"));
        assertEquals(1L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".ci_source_logs WHERE source_log_id=? AND engagement_id=?",
                Long.class, sourceB, engagementB));
        assertEquals(findingId, jdbc.queryForObject("SELECT finding_id FROM " + schema
                + ".ci_findings WHERE organization_id=? AND client_id=?", UUID.class, org, client));
        assertEquals(2L, jdbc.queryForObject("SELECT count(*) FROM " + schema
                + ".flyway_schema_history WHERE success", Long.class));
        assertTrue(jdbc.queryForObject("SELECT raw_log->>'reviewState' FROM " + schema
                + ".ci_source_logs WHERE source_log_id=?", String.class, sourceA).equals("APPROVED"));
    }
}
