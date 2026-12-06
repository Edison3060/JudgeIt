package io.muzoo.ssc.judgeit.service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.EvidenceDisposition;
import io.muzoo.ssc.judgeit.security.AuthenticatedUser;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProductionEvidenceService {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    public record EvidenceSummary(
            UUID sourceLogId,
            String title,
            String activityType,
            String outcome,
            String target,
            String authorName,
            String createdAt,
            String reviewState,
            List<String> tags,
            List<String> attachmentFilenames,
            EvidenceDisposition disposition,
            int dispositionRevision,
            long linkedFindingCount,
            String fileSha256,
            Instant importedAt) {}

    public record DispositionHistoryEntry(
            int revision,
            EvidenceDisposition disposition,
            UUID actorId,
            Instant decidedAt) {}

    public record LinkedFindingSummary(
            UUID findingId,
            String title,
            String status) {}

    public record ProvenanceInfo(
            UUID batchId,
            String sourceFilename,
            String fileSha256,
            Instant importedAt) {}

    public record EvidenceDetail(
            UUID sourceLogId,
            UUID engagementId,
            String title,
            String activityType,
            String outcome,
            String target,
            String toolUsed,
            String authorName,
            String createdAt,
            String reviewState,
            String description,
            String result,
            String codeBlock,
            String codeLanguage,
            List<String> tags,
            List<String> attachmentFilenames,
            EvidenceDisposition disposition,
            int dispositionRevision,
            List<DispositionHistoryEntry> dispositionHistory,
            List<LinkedFindingSummary> linkedFindings,
            ProvenanceInfo provenance) {}

    public record DispositionView(
            UUID sourceLogId,
            EvidenceDisposition disposition,
            int revision,
            Instant decidedAt) {}

    private record EngagementRow(UUID clientId, UUID engagementId, String issuerNamespace) {}

    private final JdbcTemplate jdbc;
    private final Clock clock;

    @Autowired
    public ProductionEvidenceService(JdbcTemplate jdbc) {
        this(jdbc, Clock.systemUTC());
    }

    ProductionEvidenceService(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public List<EvidenceSummary> listEvidence(
            AuthenticatedUser user,
            UUID engagementId,
            String rawDispositionFilter) {
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        EvidenceDisposition filter = parseOptionalDisposition(rawDispositionFilter);

        List<EvidenceSummary> all = jdbc.query(
                """
                SELECT sl.source_log_id,
                       sl.raw_log::text AS raw_log,
                       sl.file_sha256,
                       sl.imported_at,
                       COALESCE(ed.disposition, 'PENDING') AS disposition,
                       COALESCE(ed.revision, 0) AS disposition_revision,
                       (SELECT count(*)
                        FROM finding_source_links fsl
                        WHERE fsl.organization_id = sl.organization_id
                          AND fsl.client_id = sl.client_id
                          AND fsl.engagement_id = sl.engagement_id
                          AND fsl.issuer_namespace = sl.issuer_namespace
                          AND fsl.source_log_id = sl.source_log_id) AS linked_finding_count
                FROM source_logs sl
                LEFT JOIN LATERAL (
                    SELECT d.disposition, d.revision
                    FROM evidence_dispositions d
                    WHERE d.organization_id = sl.organization_id
                      AND d.client_id = sl.client_id
                      AND d.engagement_id = sl.engagement_id
                      AND d.issuer_namespace = sl.issuer_namespace
                      AND d.source_log_id = sl.source_log_id
                    ORDER BY d.revision DESC
                    LIMIT 1
                ) ed ON TRUE
                WHERE sl.organization_id = ?
                  AND sl.client_id = ?
                  AND sl.engagement_id = ?
                  AND sl.issuer_namespace = ?
                ORDER BY sl.imported_at DESC, sl.source_log_id ASC
                """,
                (rs, rowNum) -> {
                    JsonNode raw = JSON.readTree(rs.getString("raw_log"));
                    return new EvidenceSummary(
                            rs.getObject("source_log_id", UUID.class),
                            textOrNull(raw, "title"),
                            textOrNull(raw, "activityType"),
                            textOrNull(raw, "outcome"),
                            textOrNull(raw, "target"),
                            textOrNull(raw, "authorName"),
                            textOrNull(raw, "createdAt"),
                            textOrNull(raw, "reviewState"),
                            stringList(raw, "tags"),
                            stringList(raw, "attachmentFilenames"),
                            EvidenceDisposition.valueOf(rs.getString("disposition")),
                            rs.getInt("disposition_revision"),
                            rs.getLong("linked_finding_count"),
                            rs.getString("file_sha256"),
                            rs.getTimestamp("imported_at").toInstant());
                },
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace());

        if (filter == null) {
            return all;
        }
        return all.stream().filter(item -> item.disposition() == filter).toList();
    }

    public EvidenceDetail getEvidenceDetail(
            AuthenticatedUser user,
            UUID engagementId,
            UUID sourceLogId) {
        if (sourceLogId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);

        List<EvidenceDetail> baseRows = jdbc.query(
                """
                SELECT sl.source_log_id, sl.raw_log::text AS raw_log, sl.file_sha256, sl.imported_at,
                       ib.batch_id, ib.source_filename
                FROM source_logs sl
                LEFT JOIN LATERAL (
                    SELECT b.batch_id, b.source_filename
                    FROM import_batch_sources bs
                    JOIN import_batches b ON b.batch_id = bs.batch_id
                    WHERE bs.organization_id = sl.organization_id
                      AND bs.client_id = sl.client_id
                      AND bs.engagement_id = sl.engagement_id
                      AND bs.issuer_namespace = sl.issuer_namespace
                      AND bs.source_log_id = sl.source_log_id
                    ORDER BY b.imported_at ASC
                    LIMIT 1
                ) ib ON TRUE
                WHERE sl.organization_id = ?
                  AND sl.client_id = ?
                  AND sl.engagement_id = ?
                  AND sl.issuer_namespace = ?
                  AND sl.source_log_id = ?
                """,
                (rs, rowNum) -> {
                    JsonNode raw = JSON.readTree(rs.getString("raw_log"));
                    ProvenanceInfo provenance = new ProvenanceInfo(
                            rs.getObject("batch_id", UUID.class),
                            rs.getString("source_filename"),
                            rs.getString("file_sha256"),
                            rs.getTimestamp("imported_at").toInstant());
                    return new EvidenceDetail(
                            rs.getObject("source_log_id", UUID.class),
                            engagementId,
                            textOrNull(raw, "title"),
                            textOrNull(raw, "activityType"),
                            textOrNull(raw, "outcome"),
                            textOrNull(raw, "target"),
                            textOrNull(raw, "toolUsed"),
                            textOrNull(raw, "authorName"),
                            textOrNull(raw, "createdAt"),
                            textOrNull(raw, "reviewState"),
                            textOrNull(raw, "description"),
                            textOrNull(raw, "result"),
                            textOrNull(raw, "codeBlock"),
                            textOrNull(raw, "codeLanguage"),
                            stringList(raw, "tags"),
                            stringList(raw, "attachmentFilenames"),
                            EvidenceDisposition.PENDING,
                            0,
                            List.of(),
                            List.of(),
                            provenance);
                },
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId);

        if (baseRows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        EvidenceDetail base = baseRows.getFirst();

        List<DispositionHistoryEntry> history = jdbc.query(
                """
                SELECT revision, disposition, actor_id, decided_at
                FROM evidence_dispositions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND source_log_id = ?
                ORDER BY revision DESC
                """,
                (rs, rowNum) -> new DispositionHistoryEntry(
                        rs.getInt("revision"),
                        EvidenceDisposition.valueOf(rs.getString("disposition")),
                        rs.getObject("actor_id", UUID.class),
                        rs.getTimestamp("decided_at").toInstant()),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId);

        List<LinkedFindingSummary> linkedFindings = jdbc.query(
                """
                SELECT f.finding_id, f.title, f.status
                FROM finding_source_links fsl
                JOIN findings f
                  ON f.organization_id = fsl.organization_id
                 AND f.client_id = fsl.client_id
                 AND f.finding_id = fsl.finding_id
                WHERE fsl.organization_id = ?
                  AND fsl.client_id = ?
                  AND fsl.engagement_id = ?
                  AND fsl.issuer_namespace = ?
                  AND fsl.source_log_id = ?
                ORDER BY f.created_at ASC
                """,
                (rs, rowNum) -> new LinkedFindingSummary(
                        rs.getObject("finding_id", UUID.class),
                        rs.getString("title"),
                        rs.getString("status")),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId);

        EvidenceDisposition currentDisposition = history.isEmpty()
                ? EvidenceDisposition.PENDING
                : history.getFirst().disposition();
        int currentRevision = history.isEmpty() ? 0 : history.getFirst().revision();

        return new EvidenceDetail(
                base.sourceLogId(),
                base.engagementId(),
                base.title(),
                base.activityType(),
                base.outcome(),
                base.target(),
                base.toolUsed(),
                base.authorName(),
                base.createdAt(),
                base.reviewState(),
                base.description(),
                base.result(),
                base.codeBlock(),
                base.codeLanguage(),
                base.tags(),
                base.attachmentFilenames(),
                currentDisposition,
                currentRevision,
                history,
                linkedFindings,
                base.provenance());
    }

    @Transactional
    public DispositionView updateDisposition(
            AuthenticatedUser user,
            UUID engagementId,
            UUID sourceLogId,
            String rawDisposition) {
        if (sourceLogId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EvidenceDisposition disposition = parseRequiredDisposition(rawDisposition);
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);

        Long exists = jdbc.queryForObject(
                """
                SELECT count(*)
                FROM source_logs
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND source_log_id = ?
                """,
                Long.class,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId);
        if (exists == null || exists == 0) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }

        Integer nextRevision = jdbc.queryForObject(
                """
                SELECT COALESCE(MAX(revision), 0) + 1
                FROM evidence_dispositions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND source_log_id = ?
                """,
                Integer.class,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId);
        int revision = nextRevision == null ? 1 : nextRevision;
        Instant decidedAt = clock.instant();

        jdbc.update(
                """
                INSERT INTO evidence_dispositions (
                    organization_id, client_id, engagement_id, issuer_namespace,
                    source_log_id, revision, disposition, actor_id, decided_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                sourceLogId,
                revision,
                disposition.name(),
                user.userId(),
                Timestamp.from(decidedAt));

        return new DispositionView(sourceLogId, disposition, revision, decidedAt);
    }

    private EngagementRow requireOwnedEngagement(UUID organizationId, UUID engagementId) {
        if (engagementId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        List<EngagementRow> rows = jdbc.query(
                """
                SELECT client_id, engagement_id, issuer_namespace
                FROM engagements
                WHERE organization_id = ? AND engagement_id = ?
                """,
                (rs, rowNum) -> new EngagementRow(
                        rs.getObject("client_id", UUID.class),
                        rs.getObject("engagement_id", UUID.class),
                        rs.getString("issuer_namespace")),
                organizationId,
                engagementId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return rows.getFirst();
    }

    private static EvidenceDisposition parseOptionalDisposition(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseRequiredDisposition(raw);
    }

    private static EvidenceDisposition parseRequiredDisposition(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return EvidenceDisposition.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }

    private static String textOrNull(JsonNode node, String field) {
        JsonNode child = node.get(field);
        if (child == null || child.isNull()) {
            return null;
        }
        return child.asText();
    }

    private static List<String> stringList(JsonNode node, String field) {
        JsonNode array = node.get(field);
        if (array == null || array.isNull() || !array.isArray()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (JsonNode element : array) {
            out.add(element.asText());
        }
        return List.copyOf(out);
    }
}
