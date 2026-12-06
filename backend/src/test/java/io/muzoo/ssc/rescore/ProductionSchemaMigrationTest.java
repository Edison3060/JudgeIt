package io.muzoo.ssc.rescore;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ProductionSchemaMigrationTest {

    private static final List<String> EXPECTED_PRODUCTION_TABLES = List.of(
            "rescore_bootstrap",
            "organizations",
            "clients",
            "engagements",
            "users",
            "user_memberships",
            "source_logs",
            "import_batches",
            "import_source_digests",
            "import_batch_sources",
            "import_attempts",
            "evidence_dispositions",
            "findings",
            "finding_source_links",
            "finding_review_audit",
            "finding_cvss",
            "finding_references",
            "finding_priority_audit",
            "sla_policy_versions",
            "sla_assignments",
            "sla_extensions",
            "reports",
            "remediation_exports"
    );

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate tx;

    @Test
    void productionFlywayMigrationsAndTablesExist() {
        Long applied = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version IN ('1', '14', '15', '16', '17') AND success",
                Long.class);
        assertEquals(5L, applied);

        Set<String> present = Set.copyOf(jdbc.queryForList(
                "SELECT tablename FROM pg_tables WHERE schemaname = current_schema()",
                String.class));
        for (String table : EXPECTED_PRODUCTION_TABLES) {
            assertTrue(present.contains(table), "Missing production table: " + table);
        }
    }

    @Test
    void productionConstraintsSupportScopedDuplicatesAndEnforceImmutability() {
        tx.executeWithoutResult(status -> {
            status.setRollbackOnly();

            UUID orgId = UUID.randomUUID();
            UUID clientId = UUID.randomUUID();
            UUID engOne = UUID.randomUUID();
            UUID engTwo = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            UUID logId = UUID.randomUUID();
            UUID findingId = UUID.randomUUID();
            String sharedSha = "a".repeat(64);
            String logSha = "b".repeat(64);

            jdbc.update("INSERT INTO organizations (organization_id, name) VALUES (?, ?)", orgId, "Test Org");
            jdbc.update("INSERT INTO clients (organization_id, client_id, name) VALUES (?, ?, ?)",
                    orgId, clientId, "Test Client");
            jdbc.update("INSERT INTO engagements (organization_id, client_id, engagement_id, name, source_engagement_id) VALUES (?, ?, ?, ?, ?)",
                    orgId, clientId, engOne, "Engagement One", 101L);
            jdbc.update("INSERT INTO engagements (organization_id, client_id, engagement_id, name, source_engagement_id) VALUES (?, ?, ?, ?, ?)",
                    orgId, clientId, engTwo, "Engagement Two", 102L);
            jdbc.update("INSERT INTO users (user_id, email, display_name, password_hash) VALUES (?, ?, ?, ?)",
                    userId, "auditor@example.invalid", "Auditor", "$2a$12$" + "x".repeat(53));
            jdbc.update("INSERT INTO user_memberships (user_id, organization_id, role) VALUES (?, ?, 'AUDITOR')",
                    userId, orgId);

            // Identical file_sha256 succeeds across distinct engagements in the same org/client
            jdbc.update("""
                    INSERT INTO import_batches (
                        batch_id, organization_id, client_id, engagement_id, issuer_namespace,
                        source_app, source_engagement_id, source_filename, file_sha256, selected_count, omitted_count
                    ) VALUES (?, ?, ?, ?, 'research', 'RESEARCH', 101, 'export.json', ?, 1, 0)
                    """, UUID.randomUUID(), orgId, clientId, engOne, sharedSha);
            jdbc.update("""
                    INSERT INTO import_batches (
                        batch_id, organization_id, client_id, engagement_id, issuer_namespace,
                        source_app, source_engagement_id, source_filename, file_sha256, selected_count, omitted_count
                    ) VALUES (?, ?, ?, ?, 'research', 'RESEARCH', 102, 'export.json', ?, 1, 0)
                    """, UUID.randomUUID(), orgId, clientId, engTwo, sharedSha);

            // source_logs immutability trigger
            jdbc.update("""
                    INSERT INTO source_logs (
                        organization_id, client_id, engagement_id, issuer_namespace, source_log_id, raw_log, file_sha256
                    ) VALUES (?, ?, ?, 'research', ?, '{"id":"test"}'::jsonb, ?)
                    """, orgId, clientId, engOne, logId, logSha);

            jdbc.execute("SAVEPOINT before_source_update");
            DataAccessException sourceUpdateErr = assertThrows(DataAccessException.class, () ->
                    jdbc.update("UPDATE source_logs SET file_sha256 = ? WHERE source_log_id = ?", "c".repeat(64), logId));
            assertTrue(sourceUpdateErr.getMessage().contains("IMMUTABLE_SOURCE_LOG"));
            jdbc.execute("ROLLBACK TO SAVEPOINT before_source_update");

            // sla_assignments immutability trigger
            jdbc.update("""
                    INSERT INTO findings (
                        organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                        title, description, impact, remediation, status, revision, priority, created_by
                    ) VALUES (?, ?, ?, ?, 'research', 'Test Finding', 'Desc', 'Impact', 'Fix', 'FINALIZED', 2, 'HIGH', ?)
                    """, orgId, clientId, findingId, engOne, userId);

            jdbc.update("""
                    INSERT INTO sla_policy_versions (
                        organization_id, client_id, version, start_event, priority, time_basis, timezone, days
                    ) VALUES (?, ?, 1, 'FINALIZED', 'HIGH', 'ELAPSED', 'UTC', 14)
                    """, orgId, clientId);

            Instant started = Instant.parse("2026-12-01T00:00:00Z");
            Instant due = Instant.parse("2026-12-15T00:00:00Z");
            jdbc.update("""
                    INSERT INTO sla_assignments (
                        organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                        policy_version, priority, timezone, started_at, original_due_at
                    ) VALUES (?, ?, ?, ?, 'research', 1, 'HIGH', 'UTC', ?, ?)
                    """, orgId, clientId, findingId, engOne, java.sql.Timestamp.from(started), java.sql.Timestamp.from(due));

            jdbc.execute("SAVEPOINT before_sla_delete");
            DataAccessException slaDeleteErr = assertThrows(DataAccessException.class, () ->
                    jdbc.update("DELETE FROM sla_assignments WHERE finding_id = ?", findingId));
            assertTrue(slaDeleteErr.getMessage().contains("IMMUTABLE_SLA_HISTORY"));
            jdbc.execute("ROLLBACK TO SAVEPOINT before_sla_delete");
        });
    }
}
