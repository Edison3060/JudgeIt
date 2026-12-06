package io.muzoo.ssc.rescore.repository;

import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.domain.FindingIdentity;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.domain.SourceLogIdentity;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import org.springframework.jdbc.core.JdbcTemplate;

public final class FindingEvidenceRepository {
    private final JdbcTemplate jdbc;
    private final String prefix;

    public FindingEvidenceRepository(DataSource dataSource, String disposableSchema) {
        if (disposableSchema == null || !disposableSchema.matches("rescore_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("DISPOSABLE_SCHEMA_REQUIRED");
        }
        this.jdbc = new JdbcTemplate(dataSource);
        this.prefix = disposableSchema + ".";
    }

    public boolean insert(FindingSourceLink link) {
        SourceLogIdentity source = link.source();
        String sql = """
                INSERT INTO %sci_finding_source_links
                    (organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id)
                SELECT f.organization_id, f.client_id, f.finding_id, s.engagement_id, s.issuer_namespace, s.source_log_id
                  FROM %sci_findings f
                  JOIN %sci_source_logs s USING (organization_id, client_id)
                 WHERE f.organization_id=? AND f.client_id=? AND f.finding_id=?
                   AND s.engagement_id=? AND s.issuer_namespace=? AND s.source_log_id=?
                   AND to_jsonb(f)->>'status' IS NULL
                """.formatted(prefix, prefix, prefix);
        return jdbc.update(sql, source.organizationId(), source.clientId(), link.finding().findingId(),
                source.engagementId(), source.issuerNamespace(), source.sourceLogId()) == 1;
    }

    public List<FindingSourceLink> list(TrustedScope scope, UUID findingId, UUID after, int limit) {
        String sql = """
                SELECT source_log_id FROM %sci_finding_source_links
                 WHERE organization_id=? AND client_id=? AND finding_id=?
                   AND engagement_id=? AND issuer_namespace=?
                   AND (CAST(? AS uuid) IS NULL OR source_log_id > ?)
                 ORDER BY source_log_id LIMIT ?
                """.formatted(prefix);
        var finding = new FindingIdentity(scope.organizationId(), scope.clientId(), findingId);
        return jdbc.query(sql, (rs, row) -> new FindingSourceLink(finding,
                new SourceLogIdentity(scope.organizationId(), scope.clientId(), scope.engagementId(),
                        scope.issuerNamespace(), rs.getObject(1, UUID.class))),
                scope.organizationId(), scope.clientId(), findingId, scope.engagementId(),
                scope.issuerNamespace(), after, after, limit);
    }
}
