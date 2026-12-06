package io.muzoo.ssc.rescore.service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.EvidenceDisposition;
import io.muzoo.ssc.rescore.ingest.ResearchEvidenceParser;
import io.muzoo.ssc.rescore.ingest.ResearchEvidenceParser.InvalidPayload;
import io.muzoo.ssc.rescore.ingest.ResearchEvidenceParser.ParsedImport;
import io.muzoo.ssc.rescore.ingest.ResearchEvidenceParser.ParsedLog;
import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductionImportService {

    public record ImportReceipt(
            UUID batchId,
            UUID eventId,
            UUID engagementId,
            long sourceEngagementId,
            String sourceFilename,
            String fileSha256,
            int newSourceLogs,
            int reusedSourceLogs,
            int omittedLogs,
            boolean repeatedFile,
            Instant importedAt,
            List<UUID> sourceLogIds) {}

    public record ImportBatchSummary(
            UUID batchId,
            long sourceEngagementId,
            String sourceFilename,
            String fileSha256,
            int selectedCount,
            int omittedCount,
            long attemptCount,
            Instant importedAt) {}

    private record EngagementRow(
            UUID clientId,
            UUID engagementId,
            Long sourceEngagementId,
            String issuerNamespace) {}

    private final JdbcTemplate jdbc;
    private final ResearchEvidenceParser parser;
    private final Clock clock;

    @Autowired
    public ProductionImportService(JdbcTemplate jdbc, ResearchEvidenceParser parser) {
        this(jdbc, parser, Clock.systemUTC());
    }

    ProductionImportService(JdbcTemplate jdbc, ResearchEvidenceParser parser, Clock clock) {
        this.jdbc = jdbc;
        this.parser = parser;
        this.clock = clock;
    }

    @Transactional
    public ImportReceipt importEvidence(
            AuthenticatedUser user,
            UUID engagementId,
            String rawFilename,
            byte[] rawBytes) {
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);

        final String filename;
        final ParsedImport staged;
        try {
            filename = parser.normalizeFilename(rawFilename);
            staged = parser.parse(rawBytes);
        } catch (InvalidPayload invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        if (eng.sourceEngagementId() == null) {
            int updated = jdbc.update(
                    """
                    UPDATE engagements
                    SET source_engagement_id = ?
                    WHERE organization_id = ?
                      AND client_id = ?
                      AND engagement_id = ?
                      AND source_engagement_id IS NULL
                    """,
                    staged.sourceEngagementId(),
                    user.organizationId(),
                    eng.clientId(),
                    engagementId);
            if (updated == 0) {
                Long boundId = jdbc.queryForObject(
                        """
                        SELECT source_engagement_id
                        FROM engagements
                        WHERE organization_id = ? AND client_id = ? AND engagement_id = ?
                        """,
                        Long.class,
                        user.organizationId(),
                        eng.clientId(),
                        engagementId);
                if (!Objects.equals(boundId, staged.sourceEngagementId())) {
                    throw new ApiException(ApiErrorKind.CONFLICT);
                }
            }
        } else if (eng.sourceEngagementId() != staged.sourceEngagementId()) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        Instant now = clock.instant();
        Timestamp nowTs = Timestamp.from(now);

        List<ImportBatchSummary> existingBatches = jdbc.query(
                """
                SELECT batch_id, source_engagement_id, source_filename, file_sha256,
                       selected_count, omitted_count, imported_at
                FROM import_batches
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND file_sha256 = ?
                """,
                (rs, rowNum) -> new ImportBatchSummary(
                        rs.getObject("batch_id", UUID.class),
                        rs.getLong("source_engagement_id"),
                        rs.getString("source_filename"),
                        rs.getString("file_sha256"),
                        rs.getInt("selected_count"),
                        rs.getInt("omitted_count"),
                        0L,
                        rs.getTimestamp("imported_at").toInstant()),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                staged.fileSha256());

        List<UUID> sourceLogIds = staged.logs().stream().map(ParsedLog::sourceLogId).toList();

        if (!existingBatches.isEmpty()) {
            ImportBatchSummary existing = existingBatches.getFirst();
            UUID eventId = UUID.randomUUID();
            jdbc.update(
                    """
                    INSERT INTO import_attempts (
                        event_id, batch_id, actor_id, attempted_at, new_count, reused_count, repeated_file
                    ) VALUES (?, ?, ?, ?, 0, ?, TRUE)
                    """,
                    eventId,
                    existing.batchId(),
                    user.userId(),
                    nowTs,
                    existing.selectedCount());
            return new ImportReceipt(
                    existing.batchId(),
                    eventId,
                    engagementId,
                    existing.sourceEngagementId(),
                    existing.sourceFilename(),
                    existing.fileSha256(),
                    0,
                    existing.selectedCount(),
                    existing.omittedCount(),
                    true,
                    existing.importedAt(),
                    sourceLogIds);
        }

        UUID batchId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO import_batches (
                    batch_id, organization_id, client_id, engagement_id, issuer_namespace,
                    source_app, source_engagement_id, source_filename, file_sha256,
                    selected_count, omitted_count, imported_at
                ) VALUES (?, ?, ?, ?, ?, 'RESEARCH', ?, ?, ?, ?, ?, ?)
                """,
                batchId,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                staged.sourceEngagementId(),
                filename,
                staged.fileSha256(),
                staged.selectedLogCount(),
                staged.omittedLogCount(),
                nowTs);

        int newLogs = 0;
        int reusedLogs = 0;
        for (ParsedLog log : staged.logs()) {
            List<String> existingDigests = jdbc.queryForList(
                    """
                    SELECT log_sha256
                    FROM import_source_digests
                    WHERE organization_id = ?
                      AND client_id = ?
                      AND engagement_id = ?
                      AND issuer_namespace = ?
                      AND source_log_id = ?
                    """,
                    String.class,
                    user.organizationId(),
                    eng.clientId(),
                    engagementId,
                    eng.issuerNamespace(),
                    log.sourceLogId());

            if (!existingDigests.isEmpty()) {
                if (!existingDigests.getFirst().equals(log.contentSha256())) {
                    throw new ApiException(ApiErrorKind.CONFLICT);
                }
                reusedLogs++;
            } else {
                jdbc.update(
                        """
                        INSERT INTO source_logs (
                            organization_id, client_id, engagement_id, issuer_namespace,
                            source_log_id, raw_log, file_sha256, imported_at
                        ) VALUES (?, ?, ?, ?, ?, CAST(? AS jsonb), ?, ?)
                        """,
                        user.organizationId(),
                        eng.clientId(),
                        engagementId,
                        eng.issuerNamespace(),
                        log.sourceLogId(),
                        log.rawLogJson(),
                        staged.fileSha256(),
                        nowTs);
                jdbc.update(
                        """
                        INSERT INTO import_source_digests (
                            organization_id, client_id, engagement_id, issuer_namespace,
                            source_log_id, log_sha256
                        ) VALUES (?, ?, ?, ?, ?, ?)
                        """,
                        user.organizationId(),
                        eng.clientId(),
                        engagementId,
                        eng.issuerNamespace(),
                        log.sourceLogId(),
                        log.contentSha256());
                jdbc.update(
                        """
                        INSERT INTO evidence_dispositions (
                            organization_id, client_id, engagement_id, issuer_namespace,
                            source_log_id, revision, disposition, actor_id, decided_at
                        ) VALUES (?, ?, ?, ?, ?, 1, ?, ?, ?)
                        """,
                        user.organizationId(),
                        eng.clientId(),
                        engagementId,
                        eng.issuerNamespace(),
                        log.sourceLogId(),
                        EvidenceDisposition.PENDING.name(),
                        user.userId(),
                        nowTs);
                newLogs++;
            }

            jdbc.update(
                    """
                    INSERT INTO import_batch_sources (
                        batch_id, organization_id, client_id, engagement_id, issuer_namespace, source_log_id
                    ) VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    batchId,
                    user.organizationId(),
                    eng.clientId(),
                    engagementId,
                    eng.issuerNamespace(),
                    log.sourceLogId());
        }

        UUID eventId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO import_attempts (
                    event_id, batch_id, actor_id, attempted_at, new_count, reused_count, repeated_file
                ) VALUES (?, ?, ?, ?, ?, ?, FALSE)
                """,
                eventId,
                batchId,
                user.userId(),
                nowTs,
                newLogs,
                reusedLogs);

        return new ImportReceipt(
                batchId,
                eventId,
                engagementId,
                staged.sourceEngagementId(),
                filename,
                staged.fileSha256(),
                newLogs,
                reusedLogs,
                staged.omittedLogCount(),
                false,
                now,
                sourceLogIds);
    }

    public List<ImportBatchSummary> listImports(AuthenticatedUser user, UUID engagementId) {
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        return jdbc.query(
                """
                SELECT ib.batch_id,
                       ib.source_engagement_id,
                       ib.source_filename,
                       ib.file_sha256,
                       ib.selected_count,
                       ib.omitted_count,
                       (SELECT count(*) FROM import_attempts ia WHERE ia.batch_id = ib.batch_id) AS attempt_count,
                       ib.imported_at
                FROM import_batches ib
                WHERE ib.organization_id = ?
                  AND ib.client_id = ?
                  AND ib.engagement_id = ?
                  AND ib.issuer_namespace = ?
                ORDER BY ib.imported_at DESC, ib.batch_id DESC
                """,
                (rs, rowNum) -> new ImportBatchSummary(
                        rs.getObject("batch_id", UUID.class),
                        rs.getLong("source_engagement_id"),
                        rs.getString("source_filename"),
                        rs.getString("file_sha256"),
                        rs.getInt("selected_count"),
                        rs.getInt("omitted_count"),
                        rs.getLong("attempt_count"),
                        rs.getTimestamp("imported_at").toInstant()),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace());
    }

    private EngagementRow requireOwnedEngagement(UUID organizationId, UUID engagementId) {
        if (engagementId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        List<EngagementRow> rows = jdbc.query(
                """
                SELECT client_id, engagement_id, source_engagement_id, issuer_namespace
                FROM engagements
                WHERE organization_id = ? AND engagement_id = ?
                """,
                (rs, rowNum) -> {
                    Object rawSourceId = rs.getObject("source_engagement_id");
                    Long sourceId = rawSourceId == null ? null : ((Number) rawSourceId).longValue();
                    return new EngagementRow(
                            rs.getObject("client_id", UUID.class),
                            rs.getObject("engagement_id", UUID.class),
                            sourceId,
                            rs.getString("issuer_namespace"));
                },
                organizationId,
                engagementId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return rows.getFirst();
    }
}
