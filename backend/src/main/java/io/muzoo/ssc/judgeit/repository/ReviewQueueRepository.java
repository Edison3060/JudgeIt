package io.muzoo.ssc.judgeit.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.domain.EvidenceDisposition;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import org.springframework.jdbc.core.JdbcTemplate;

public final class ReviewQueueRepository {
    public record Decision(EvidenceDisposition disposition, int revision,
                           UUID actorId, OffsetDateTime decidedAt) {}

    public record Item(UUID sourceLogId, String title, String sourceReviewState, Decision review) {}

    private final JdbcTemplate jdbc;
    private final String prefix;

    public ReviewQueueRepository(DataSource dataSource, String disposableSchema) {
        if (disposableSchema == null || !disposableSchema.matches("judgeit_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("DISPOSABLE_SCHEMA_REQUIRED");
        }
        this.jdbc = new JdbcTemplate(dataSource);
        this.prefix = disposableSchema + ".";
    }

    public List<Item> list(TrustedScope scope, EvidenceDisposition filter, UUID after, int limit) {
        String sql = """
                SELECT s.source_log_id, s.raw_log->>'title', s.raw_log->>'reviewState',
                       COALESCE(d.disposition, 'PENDING'), COALESCE(d.revision, 0), d.actor_id, d.decided_at
                  FROM %sci_source_logs s
                  LEFT JOIN LATERAL (
                      SELECT disposition, revision, actor_id, decided_at
                        FROM %sci_evidence_dispositions d
                       WHERE (d.organization_id, d.client_id, d.engagement_id, d.issuer_namespace, d.source_log_id)
                           = (s.organization_id, s.client_id, s.engagement_id, s.issuer_namespace, s.source_log_id)
                       ORDER BY revision DESC LIMIT 1
                  ) d ON true
                 WHERE s.organization_id=? AND s.client_id=? AND s.engagement_id=? AND s.issuer_namespace=?
                   AND (CAST(? AS uuid) IS NULL OR s.source_log_id > ?)
                   AND (CAST(? AS varchar) IS NULL OR COALESCE(d.disposition, 'PENDING') = ?)
                 ORDER BY s.source_log_id LIMIT ?
                """.formatted(prefix, prefix);
        String state = filter == null ? null : filter.name();
        return jdbc.query(sql, (rs, row) -> new Item(rs.getObject(1, UUID.class),
                rs.getString(2), rs.getString(3), new Decision(EvidenceDisposition.valueOf(rs.getString(4)),
                rs.getInt(5), rs.getObject(6, UUID.class), rs.getObject(7, OffsetDateTime.class))),
                scope.organizationId(), scope.clientId(), scope.engagementId(), scope.issuerNamespace(),
                after, after, state, state, limit);
    }

    public boolean append(TrustedScope scope, UUID sourceLogId, EvidenceDisposition disposition,
                          int expectedRevision, UUID actorId) {
        String sql = """
                INSERT INTO %sci_evidence_dispositions
                    (organization_id, client_id, engagement_id, issuer_namespace, source_log_id,
                     revision, disposition, actor_id)
                SELECT s.organization_id, s.client_id, s.engagement_id, s.issuer_namespace, s.source_log_id,
                       ?, ?, ?
                  FROM %sci_source_logs s
                 WHERE s.organization_id=? AND s.client_id=? AND s.engagement_id=?
                   AND s.issuer_namespace=? AND s.source_log_id=?
                   AND COALESCE((
                       SELECT max(d.revision)
                         FROM %sci_evidence_dispositions d
                        WHERE (d.organization_id, d.client_id, d.engagement_id, d.issuer_namespace, d.source_log_id)
                            = (s.organization_id, s.client_id, s.engagement_id, s.issuer_namespace, s.source_log_id)
                   ), 0) = ?
                   AND (? <> 'LINKED' OR EXISTS (
                       SELECT 1 FROM %sci_finding_source_links l
                        WHERE (l.organization_id, l.client_id, l.engagement_id, l.issuer_namespace, l.source_log_id)
                            = (s.organization_id, s.client_id, s.engagement_id, s.issuer_namespace, s.source_log_id)
                   ))
                ON CONFLICT DO NOTHING
                """.formatted(prefix, prefix, prefix, prefix);
        return jdbc.update(sql, Math.addExact(expectedRevision, 1), disposition.name(), actorId,
                scope.organizationId(), scope.clientId(), scope.engagementId(), scope.issuerNamespace(),
                sourceLogId, expectedRevision, disposition.name()) == 1;
    }
}
