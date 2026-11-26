package io.muzoo.ssc.judgeit.sla;

import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

final class SlaExceptionStore {
    record Change(long revision, Instant priorDueAt, Instant dueAt, UUID actorId,
                  String rationale, Instant recordedAt) {}

    record Assignment(UUID findingId, int policyVersion, String timezone, Instant startedAt,
                      Instant originalDueAt, Change latest) {
        long revision() {
            return latest == null ? 0 : latest.revision();
        }

        Instant dueAt() {
            return latest == null ? originalDueAt : latest.dueAt();
        }
    }

    private final JdbcTemplate jdbc;
    private final String prefix;

    SlaExceptionStore(JdbcTemplate jdbc, String disposableSchema) {
        this.jdbc = Objects.requireNonNull(jdbc);
        if (disposableSchema == null || !disposableSchema.matches("judgeit_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("DISPOSABLE_SCHEMA_REQUIRED");
        }
        this.prefix = disposableSchema + ".";
    }

    boolean assign(TrustedScope scope, SlaService.Deadline calculated) {
        if (!scope.organizationId().equals(calculated.policyKey().organizationId())
                || !scope.clientId().equals(calculated.policyKey().clientId())) {
            return false;
        }
        String sql = """
                INSERT INTO %sci_sla_assignments
                SELECT f.organization_id, f.client_id, f.finding_id, f.authoring_engagement_id,
                       f.authoring_issuer, p.version, p.timezone, ?, ?
                  FROM %sci_findings f
                  JOIN %sci_sla_policy_versions p USING (organization_id, client_id)
                 WHERE f.organization_id=? AND f.client_id=? AND f.finding_id=?
                   AND f.authoring_engagement_id=? AND f.authoring_issuer=? AND f.status='FINALIZED'
                   AND p.version=? AND p.timezone=? AND p.time_basis=?
                """.formatted(prefix, prefix, prefix);
        return jdbc.update(sql, utc(calculated.startedAt()), utc(calculated.dueAt()),
                scope.organizationId(), scope.clientId(), calculated.findingId(), scope.engagementId(),
                scope.issuerNamespace(), calculated.policyKey().version(), calculated.timezone(),
                calculated.basis().name()) == 1;
    }

    Optional<Assignment> find(TrustedScope scope, UUID findingId) {
        String sql = """
                SELECT a.policy_version, a.timezone, a.started_at, a.original_due_at,
                       c.revision, c.prior_due_at, c.due_at, c.actor_id, c.rationale, c.recorded_at
                  FROM %sci_sla_assignments a
                  LEFT JOIN LATERAL (
                      SELECT revision, prior_due_at, due_at, actor_id, rationale, recorded_at
                        FROM %sci_sla_extensions
                       WHERE organization_id=a.organization_id AND client_id=a.client_id AND finding_id=a.finding_id
                       ORDER BY revision DESC LIMIT 1
                  ) c ON true
                 WHERE a.organization_id=? AND a.client_id=? AND a.finding_id=?
                   AND a.engagement_id=? AND a.issuer_namespace=?
                """.formatted(prefix, prefix);
        return jdbc.query(sql, (rs, row) -> {
            long revision = rs.getLong("revision");
            Change change = revision == 0 ? null : new Change(revision, instant(rs, "prior_due_at"),
                    instant(rs, "due_at"), rs.getObject("actor_id", UUID.class), rs.getString("rationale"),
                    instant(rs, "recorded_at"));
            return new Assignment(findingId, rs.getInt("policy_version"), rs.getString("timezone"),
                    instant(rs, "started_at"), instant(rs, "original_due_at"), change);
        }, scope.organizationId(), scope.clientId(), findingId, scope.engagementId(),
                scope.issuerNamespace()).stream().findFirst();
    }

    boolean append(TrustedScope scope, UUID findingId, Change change) {
        String sql = """
                INSERT INTO %sci_sla_extensions
                SELECT organization_id, client_id, finding_id, ?, ?, ?, ?, ?, ?
                  FROM %sci_sla_assignments
                 WHERE organization_id=? AND client_id=? AND finding_id=? AND engagement_id=? AND issuer_namespace=?
                ON CONFLICT (organization_id, client_id, finding_id, revision) DO NOTHING
                """.formatted(prefix, prefix);
        return jdbc.update(sql, change.revision(), utc(change.priorDueAt()), utc(change.dueAt()), change.actorId(),
                change.rationale(), utc(change.recordedAt()), scope.organizationId(), scope.clientId(), findingId,
                scope.engagementId(), scope.issuerNamespace()) == 1;
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        return row.getObject(column, OffsetDateTime.class).toInstant();
    }
}
