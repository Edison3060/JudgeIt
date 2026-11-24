package io.muzoo.ssc.judgeit.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.Finding.DraftText;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import org.springframework.jdbc.core.JdbcTemplate;

public final class FindingRepository {
    private static final String SCOPE = """
            f.organization_id=? AND f.client_id=? AND f.authoring_engagement_id=? AND f.authoring_issuer=?
            """;

    private final JdbcTemplate jdbc;
    private final String prefix;

    public FindingRepository(DataSource dataSource, String disposableSchema) {
        if (disposableSchema == null || !disposableSchema.matches("judgeit_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("DISPOSABLE_SCHEMA_REQUIRED");
        }
        this.jdbc = new JdbcTemplate(dataSource);
        this.prefix = disposableSchema + ".";
    }

    public boolean insert(TrustedScope scope, UUID findingId, UUID actor, UUID request,
                          UUID sourceLogId, DraftText text) {
        String sql = """
                WITH created AS (
                    INSERT INTO %sci_findings
                        (organization_id, client_id, finding_id, title, authoring_engagement_id,
                         authoring_issuer, created_by, create_request_id, description, impact,
                         remediation, status, revision)
                    SELECT organization_id, client_id, ?, ?, engagement_id, issuer_namespace,
                           ?, ?, ?, ?, ?, 'DRAFT', 1
                      FROM %sci_source_logs
                     WHERE organization_id=? AND client_id=? AND engagement_id=?
                       AND issuer_namespace=? AND source_log_id=?
                    RETURNING organization_id, client_id, finding_id,
                              authoring_engagement_id, authoring_issuer
                )
                INSERT INTO %sci_finding_source_links
                    (organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id)
                SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, ?
                  FROM created
                """.formatted(prefix, prefix, prefix);
        return jdbc.update(sql, findingId, text.title(), actor, request, text.description(),
                text.impact(), text.remediation(), scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), sourceLogId, sourceLogId) == 1;
    }

    public Optional<Finding> find(TrustedScope scope, UUID findingId) {
        String sql = projection() + " FROM " + prefix + "ci_findings f WHERE " + SCOPE
                + " AND f.finding_id=?";
        return jdbc.query(sql, FindingRepository::row, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId).stream().findFirst();
    }

    public List<Finding> list(TrustedScope scope, UUID after, int limit) {
        String sql = projection() + " FROM " + prefix + "ci_findings f WHERE " + SCOPE
                + " AND (CAST(? AS uuid) IS NULL OR f.finding_id > ?) ORDER BY f.finding_id LIMIT ?";
        return jdbc.query(sql, FindingRepository::row, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), after, after, limit);
    }

    public Optional<Finding> edit(TrustedScope scope, UUID findingId, long expectedRevision, DraftText text) {
        String sql = """
                WITH edited AS (
                    UPDATE %sci_findings f
                       SET title=?, description=?, impact=?, remediation=?, revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status='DRAFT'
                    RETURNING f.*
                )
                %s FROM edited f
                """.formatted(prefix, SCOPE, projection());
        return jdbc.query(sql, FindingRepository::row, text.title(), text.description(),
                text.impact(), text.remediation(), scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision).stream().findFirst();
    }

    public Optional<Finding> transition(TrustedScope scope, UUID findingId, long expectedRevision,
                                        Finding.Status from, Finding.Status to, UUID actor) {
        String sql = """
                WITH changed AS (
                    UPDATE %sci_findings f SET status=?, revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status=?
                       AND ((f.status='DRAFT' AND ?='IN_REVIEW')
                         OR (f.status='IN_REVIEW' AND ?='WITHDRAWN')
                         OR (f.status='IN_REVIEW' AND ?='FINALIZED' AND EXISTS (
                            SELECT 1 FROM %sci_finding_review_audit a
                             WHERE a.organization_id=f.organization_id AND a.client_id=f.client_id
                               AND a.finding_id=f.finding_id AND a.revision=f.revision
                               AND a.result_status='IN_REVIEW' AND a.actor_id<>?
                         )))
                    RETURNING f.*
                ), audited AS (
                    INSERT INTO %sci_finding_review_audit
                       (organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                        revision, actor_id, prior_status, result_status)
                    SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer,
                           revision, ?, ?, status FROM changed
                    RETURNING finding_id
                )
                %s FROM changed f JOIN audited a ON a.finding_id=f.finding_id
                """.formatted(prefix, SCOPE, prefix, prefix, projection());
        return jdbc.query(sql, FindingRepository::row, to.name(), scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision, from.name(),
                to.name(), to.name(), to.name(), actor, actor, from.name()).stream().findFirst();
    }

    public Optional<Long> attachObservation(TrustedScope scope, UUID findingId, long expectedRevision,
                                            UUID vulnerability, UUID asset, UUID existingSource,
                                            UUID additionalSource) {
        String sql = """
                WITH changed AS (
                    UPDATE %sci_findings f
                       SET grouping_vulnerability_id=?, grouping_asset_id=?, revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status='DRAFT'
                       AND (f.grouping_vulnerability_id IS NULL OR
                           (f.grouping_vulnerability_id=? AND f.grouping_asset_id=?))
                       AND EXISTS (SELECT 1 FROM %sci_finding_source_links l
                           WHERE l.organization_id=f.organization_id AND l.client_id=f.client_id
                             AND l.finding_id=f.finding_id AND l.engagement_id=f.authoring_engagement_id
                             AND l.issuer_namespace=f.authoring_issuer AND l.source_log_id=?)
                       AND EXISTS (SELECT 1 FROM %sci_source_logs s
                           WHERE s.organization_id=f.organization_id AND s.client_id=f.client_id
                             AND s.engagement_id=f.authoring_engagement_id AND s.issuer_namespace=f.authoring_issuer
                             AND s.source_log_id=?)
                    RETURNING f.*
                ), attached AS (
                    INSERT INTO %sci_finding_source_links
                        (organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id)
                    SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, ?
                      FROM changed
                    RETURNING finding_id
                )
                SELECT c.revision FROM changed c JOIN attached a ON a.finding_id=c.finding_id
                """.formatted(prefix, SCOPE, prefix, prefix, prefix);
        return jdbc.query(sql, (rs, row) -> rs.getLong(1), vulnerability, asset, scope.organizationId(),
                scope.clientId(), scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision,
                vulnerability, asset, existingSource, additionalSource, additionalSource).stream().findFirst();
    }

    private String projection() {
        return """
                SELECT f.organization_id, f.client_id, f.finding_id, f.title, f.description,
                       f.impact, f.remediation, f.status, f.revision,
                       ARRAY(SELECT l.source_log_id FROM %sci_finding_source_links l
                              WHERE l.organization_id=f.organization_id AND l.client_id=f.client_id
                                AND l.finding_id=f.finding_id AND l.engagement_id=f.authoring_engagement_id
                                AND l.issuer_namespace=f.authoring_issuer ORDER BY l.source_log_id) AS source_ids
                """.formatted(prefix);
    }

    private static Finding row(ResultSet rs, int index) throws SQLException {
        var identity = new FindingIdentity(rs.getObject("organization_id", UUID.class),
                rs.getObject("client_id", UUID.class), rs.getObject("finding_id", UUID.class));
        var text = new DraftText(rs.getString("title"), rs.getString("description"),
                rs.getString("impact"), rs.getString("remediation"));
        List<UUID> sourceIds = new ArrayList<>();
        var array = rs.getArray("source_ids");
        try (var sources = array.getResultSet()) {
            while (sources.next()) {
                sourceIds.add(UUID.fromString(sources.getString(2)));
            }
        } finally {
            array.free();
        }
        return new Finding(identity, text, Finding.Status.valueOf(rs.getString("status")),
                rs.getLong("revision"), sourceIds);
    }
}
