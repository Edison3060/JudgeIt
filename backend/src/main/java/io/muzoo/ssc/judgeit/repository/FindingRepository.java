package io.muzoo.ssc.judgeit.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Nomenclature;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Recorded;
import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.Finding.DraftText;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingReference;
import io.muzoo.ssc.judgeit.domain.FindingPriority;
import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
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

    public Optional<Recorded> recordCvss(TrustedScope scope, UUID findingId, long expectedRevision,
                                         UUID actor, CvssAssessment assessment) {
        String sql = """
                WITH changed AS (
                    UPDATE %sci_findings f SET revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status='DRAFT'
                    RETURNING organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision
                )
                INSERT INTO %sci_finding_cvss
                    (organization_id, client_id, finding_id, engagement_id, issuer_namespace, finding_revision,
                     standard_version, vector, nomenclature, base_score, score, engine, scored_by)
                SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision,
                       ?, ?, ?, ?, ?, ?, ? FROM changed
                RETURNING finding_revision, vector, nomenclature, base_score, score, engine, scored_by, recorded_at
                """.formatted(prefix, SCOPE, prefix);
        return jdbc.query(sql, FindingRepository::cvssRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision,
                CvssAssessment.STANDARD_VERSION, assessment.vector(), assessment.nomenclature().name(),
                assessment.baseScore(), assessment.score(), assessment.engine(), actor).stream().findFirst();
    }

    public Optional<Recorded> currentCvss(TrustedScope scope, UUID findingId) {
        String sql = """
                SELECT a.finding_revision, a.vector, a.nomenclature, a.base_score, a.score,
                       a.engine, a.scored_by, a.recorded_at
                  FROM %sci_findings f
                  JOIN %sci_finding_cvss a ON a.organization_id=f.organization_id AND a.client_id=f.client_id
                   AND a.finding_id=f.finding_id AND a.engagement_id=f.authoring_engagement_id
                   AND a.issuer_namespace=f.authoring_issuer
                 WHERE %s AND f.finding_id=?
                 ORDER BY a.finding_revision DESC LIMIT 1
                """.formatted(prefix, prefix, SCOPE);
        return jdbc.query(sql, FindingRepository::cvssRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId).stream().findFirst();
    }

    public Optional<FindingReference.Recorded> addReference(TrustedScope scope, UUID findingId, long expectedRevision,
                                                          FindingReference reference, UUID actor) {
        String sql = """
                WITH changed AS (
                    UPDATE %sci_findings f SET revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status='DRAFT'
                       AND (SELECT count(*) FROM %sci_finding_references r
                            WHERE r.organization_id=f.organization_id AND r.client_id=f.client_id
                              AND r.finding_id=f.finding_id) < 100
                    RETURNING organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision
                )
                INSERT INTO %sci_finding_references
                    (organization_id, client_id, finding_id, engagement_id, issuer_namespace, finding_revision,
                     reference_type, identifier, link, verified_on, recorded_by)
                SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision,
                       ?, ?, ?, ?, ? FROM changed
                RETURNING finding_revision, reference_type, identifier, link, verified_on, recorded_by
                """.formatted(prefix, SCOPE, prefix, prefix);
        return jdbc.query(sql, FindingRepository::referenceRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision,
                reference.type().name(), reference.identifier(), reference.link(), reference.verifiedOn(), actor)
                .stream().findFirst();
    }

    public List<FindingReference.Recorded> references(TrustedScope scope, UUID findingId) {
        String sql = """
                SELECT r.finding_revision, r.reference_type, r.identifier, r.link, r.verified_on, r.recorded_by
                  FROM %sci_findings f
                  JOIN %sci_finding_references r ON r.organization_id=f.organization_id AND r.client_id=f.client_id
                   AND r.finding_id=f.finding_id AND r.engagement_id=f.authoring_engagement_id
                   AND r.issuer_namespace=f.authoring_issuer
                 WHERE %s AND f.finding_id=?
                 ORDER BY r.finding_revision
                """.formatted(prefix, prefix, SCOPE);
        return jdbc.query(sql, FindingRepository::referenceRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId);
    }

    private static FindingReference.Recorded referenceRow(ResultSet rs, int index) throws SQLException {
        var reference = new FindingReference(FindingReference.Type.valueOf(rs.getString("reference_type")),
                rs.getString("identifier"), rs.getString("link"), rs.getObject("verified_on", LocalDate.class));
        return new FindingReference.Recorded(reference, rs.getObject("recorded_by", UUID.class),
                rs.getLong("finding_revision"));
    }

    public Optional<FindingPriority> recordPriority(TrustedScope scope, UUID findingId, long expectedRevision,
                                                    Level priority, String rationale, UUID actor) {
        String sql = """
                WITH previous AS (
                    SELECT a.priority FROM %sci_finding_priority_audit a
                     WHERE a.organization_id=? AND a.client_id=? AND a.engagement_id=?
                       AND a.issuer_namespace=? AND a.finding_id=?
                     ORDER BY a.finding_revision DESC LIMIT 1
                ), changed AS (
                    UPDATE %sci_findings f SET revision=revision+1
                     WHERE %s AND f.finding_id=? AND f.revision=? AND f.status='DRAFT'
                       AND (SELECT priority FROM previous) IS DISTINCT FROM ?
                    RETURNING organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision
                )
                INSERT INTO %sci_finding_priority_audit
                    (organization_id, client_id, finding_id, engagement_id, issuer_namespace, finding_revision,
                     prior_priority, priority, rationale, recorded_by)
                SELECT organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer, revision,
                       (SELECT priority FROM previous), ?, ?, ? FROM changed
                RETURNING finding_revision, prior_priority, priority, rationale, recorded_by, recorded_at
                """.formatted(prefix, prefix, SCOPE, prefix);
        return jdbc.query(sql, FindingRepository::priorityRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, expectedRevision, priority.name(),
                priority.name(), rationale, actor).stream().findFirst();
    }

    public List<FindingPriority> priorityHistory(TrustedScope scope, UUID findingId, Long before, int limit) {
        String sql = """
                SELECT a.finding_revision, a.prior_priority, a.priority, a.rationale, a.recorded_by, a.recorded_at
                  FROM %sci_findings f
                  JOIN %sci_finding_priority_audit a ON a.organization_id=f.organization_id
                   AND a.client_id=f.client_id AND a.finding_id=f.finding_id
                   AND a.engagement_id=f.authoring_engagement_id AND a.issuer_namespace=f.authoring_issuer
                 WHERE %s AND f.finding_id=? AND (CAST(? AS bigint) IS NULL OR a.finding_revision < ?)
                 ORDER BY a.finding_revision DESC LIMIT ?
                """.formatted(prefix, prefix, SCOPE);
        return jdbc.query(sql, FindingRepository::priorityRow, scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), findingId, before, before, limit);
    }

    private static FindingPriority priorityRow(ResultSet rs, int index) throws SQLException {
        String priorPriority = rs.getString("prior_priority");
        return new FindingPriority(priorPriority == null ? null : Level.valueOf(priorPriority),
                Level.valueOf(rs.getString("priority")), rs.getString("rationale"),
                rs.getObject("recorded_by", UUID.class), rs.getLong("finding_revision"),
                rs.getObject("recorded_at", OffsetDateTime.class).toInstant());
    }

    private static Recorded cvssRow(ResultSet rs, int index) throws SQLException {
        var assessment = new CvssAssessment(rs.getString("vector"), Nomenclature.valueOf(rs.getString("nomenclature")),
                rs.getBigDecimal("base_score"), rs.getBigDecimal("score"), rs.getString("engine"));
        return new Recorded(assessment, rs.getLong("finding_revision"), rs.getObject("scored_by", UUID.class),
                rs.getObject("recorded_at", OffsetDateTime.class).toInstant());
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
