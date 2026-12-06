package io.muzoo.ssc.rescore.repository;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

import io.muzoo.ssc.rescore.domain.SourceEvidence;
import io.muzoo.ssc.rescore.domain.SourceEvidence.Provenance;
import io.muzoo.ssc.rescore.ingest.LegacyResearchParser.StagedImport;
import io.muzoo.ssc.rescore.ingest.LegacyResearchParser.StagedLog;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public final class ImportRepository {
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;
    private final String prefix;

    public record TrustedScope(UUID organizationId, UUID clientId, UUID engagementId,
                               String issuerNamespace) {
        public TrustedScope {
            Objects.requireNonNull(organizationId);
            Objects.requireNonNull(clientId);
            Objects.requireNonNull(engagementId);
            if (issuerNamespace == null
                    || !issuerNamespace.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,79}")) {
                throw new IllegalArgumentException("INVALID_ISSUER_NAMESPACE");
            }
        }
    }

    public record ImportReceipt(UUID batchId, int newSourceLogs, int reusedSourceLogs,
                                int unknownOmittedLogs, boolean repeatedFile) {}

    public record AuditEvent(UUID eventId, UUID actorId, OffsetDateTime attemptedAt) {
        public AuditEvent {
            Objects.requireNonNull(eventId);
            Objects.requireNonNull(actorId);
            Objects.requireNonNull(attemptedAt);
        }
    }

    private record BatchRow(UUID batchId, UUID organizationId, UUID clientId, UUID engagementId,
                            String issuer, long sourceEngagementId, int selected, int omitted) {}

    public static final class ImportConflict extends IllegalArgumentException {
        private final String code;

        public ImportConflict(String code) {
            super(code);
            this.code = code;
        }

        public String code() {
            return code;
        }
    }

    public ImportRepository(DataSource dataSource, String disposableSchema) {
        Objects.requireNonNull(dataSource);
        if (disposableSchema == null || !disposableSchema.matches("rescore_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("DISPOSABLE_SCHEMA_REQUIRED");
        }
        this.prefix = disposableSchema + ".";
        this.jdbc = new JdbcTemplate(dataSource);
        this.transaction = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    public Optional<SourceEvidence> findSource(TrustedScope scope, UUID sourceLogId) {
        Objects.requireNonNull(scope);
        Objects.requireNonNull(sourceLogId);
        String sql = """
                SELECT s.raw_log->>'title', s.raw_log->>'target', s.raw_log->>'description',
                       s.raw_log->>'result', s.raw_log->>'codeBlock', s.raw_log->>'codeLanguage',
                       s.raw_log->>'createdAt', s.raw_log->>'reviewState',
                       ARRAY(SELECT jsonb_array_elements_text(
                           CASE WHEN jsonb_typeof(s.raw_log->'attachmentFilenames') = 'array'
                                THEN s.raw_log->'attachmentFilenames' ELSE '[]'::jsonb END)),
                       b.source_engagement_id, b.batch_id, s.file_sha256, d.log_sha256
                  FROM %sci_source_logs s
                  JOIN %sci_import_source_digests d
                    USING (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
                  JOIN %sci_import_batches b
                    USING (organization_id, client_id, engagement_id, issuer_namespace, file_sha256)
                 WHERE s.organization_id=? AND s.client_id=? AND s.engagement_id=?
                   AND s.issuer_namespace=? AND s.source_log_id=?
                """.formatted(prefix, prefix, prefix);
        return jdbc.query(sql, (rs, row) -> {
            var filenames = rs.getArray(9);
            try {
                return new SourceEvidence(sourceLogId, rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), rs.getString(8), Arrays.asList((String[]) filenames.getArray()),
                        new Provenance(scope.issuerNamespace(), rs.getString(10),
                                rs.getObject(11, UUID.class), rs.getString(12), rs.getString(13)));
            } finally {
                filenames.free();
            }
        }, scope.organizationId(), scope.clientId(), scope.engagementId(), scope.issuerNamespace(),
                sourceLogId).stream().findFirst();
    }

    public ImportReceipt record(TrustedScope scope, StagedImport batch) {
        return recordTransaction(scope, batch, null);
    }

    public ImportReceipt recordAudited(TrustedScope scope, StagedImport batch, AuditEvent event) {
        return recordTransaction(scope, batch, Objects.requireNonNull(event));
    }

    private ImportReceipt recordTransaction(TrustedScope scope, StagedImport batch, AuditEvent event) {
        Objects.requireNonNull(scope);
        Objects.requireNonNull(batch);
        try {
            return Objects.requireNonNull(transaction.execute(status -> {
                ImportReceipt receipt = apply(scope, batch);
                if (event != null) {
                    appendAudit(receipt, event);
                }
                return receipt;
            }));
        } catch (DataIntegrityViolationException collision) {
            throw new ImportConflict("IMPORT_CONCURRENT_OR_CONSTRAINT_REJECTED");
        }
    }

    private void appendAudit(ImportReceipt receipt, AuditEvent event) {
        jdbc.update("INSERT INTO " + prefix + "ci_import_attempts"
                + " (event_id, batch_id, actor_id, attempted_at, new_count, reused_count, repeated_file)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)", event.eventId(), receipt.batchId(),
                event.actorId(), event.attemptedAt(), receipt.newSourceLogs(),
                receipt.reusedSourceLogs(), receipt.repeatedFile());
    }

    private ImportReceipt apply(TrustedScope scope, StagedImport batch) {
        List<BatchRow> prior = jdbc.query("SELECT batch_id, organization_id, client_id,"
                + " engagement_id, issuer_namespace, source_engagement_id, selected_count, omitted_count"
                + " FROM " + prefix + "ci_import_batches WHERE file_sha256=?",
                (rs, row) -> new BatchRow(rs.getObject(1, UUID.class),
                        rs.getObject(2, UUID.class), rs.getObject(3, UUID.class),
                        rs.getObject(4, UUID.class), rs.getString(5), rs.getLong(6),
                        rs.getInt(7), rs.getInt(8)), batch.fileSha256());

        if (!prior.isEmpty()) {
            BatchRow previous = prior.get(0);
            if (!previous.organizationId().equals(scope.organizationId())
                    || !previous.clientId().equals(scope.clientId())
                    || !previous.engagementId().equals(scope.engagementId())
                    || !previous.issuer().equals(scope.issuerNamespace())
                    || previous.sourceEngagementId() != batch.sourceEngagementId()
                    || previous.selected() != batch.selectedLogCount()
                    || previous.omitted() != batch.omittedLogCount()) {
                throw new ImportConflict("IMPORT_SCOPE_CONFLICT");
            }
            return new ImportReceipt(previous.batchId(), 0, batch.selectedLogCount(),
                    batch.omittedLogCount(), true);
        }

        UUID batchId = UUID.randomUUID();
        jdbc.update("INSERT INTO " + prefix + "ci_import_batches"
                + " (batch_id, organization_id, client_id, engagement_id, issuer_namespace,"
                + " source_app, source_engagement_id, file_sha256, selected_count, omitted_count)"
                + " VALUES (?, ?, ?, ?, ?, 'RESEARCH', ?, ?, ?, ?)",
                batchId, scope.organizationId(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace(), batch.sourceEngagementId(), batch.fileSha256(),
                batch.selectedLogCount(), batch.omittedLogCount());

        int newlyInserted = 0;
        for (StagedLog log : batch.logs()) {
            List<String> digests = jdbc.query("SELECT log_sha256 FROM "
                    + prefix + "ci_import_source_digests WHERE organization_id=?"
                    + " AND client_id=? AND engagement_id=? AND issuer_namespace=? AND source_log_id=?",
                    (rs, row) -> rs.getString(1), scope.organizationId(), scope.clientId(),
                    scope.engagementId(), scope.issuerNamespace(), log.sourceLogId());
            if (!digests.isEmpty()) {
                if (!digests.get(0).equals(log.logSha256())) {
                    throw new ImportConflict("IMPORT_CONTENT_CONFLICT");
                }
            } else {
                jdbc.update("INSERT INTO " + prefix + "ci_source_logs"
                        + " (organization_id, client_id, engagement_id, issuer_namespace,"
                        + " source_log_id, raw_log, file_sha256) VALUES (?, ?, ?, ?, ?, ?::jsonb, ?)",
                        scope.organizationId(), scope.clientId(), scope.engagementId(),
                        scope.issuerNamespace(), log.sourceLogId(), log.rawLogJson(),
                        batch.fileSha256());
                jdbc.update("INSERT INTO " + prefix + "ci_import_source_digests"
                        + " (organization_id, client_id, engagement_id, issuer_namespace,"
                        + " source_log_id, log_sha256) VALUES (?, ?, ?, ?, ?, ?)",
                        scope.organizationId(), scope.clientId(), scope.engagementId(),
                        scope.issuerNamespace(), log.sourceLogId(), log.logSha256());
                newlyInserted++;
            }
            jdbc.update("INSERT INTO " + prefix + "ci_import_batch_sources"
                    + " (batch_id, organization_id, client_id, engagement_id,"
                    + " issuer_namespace, source_log_id) VALUES (?, ?, ?, ?, ?, ?)",
                    batchId, scope.organizationId(), scope.clientId(), scope.engagementId(),
                    scope.issuerNamespace(), log.sourceLogId());
        }
        return new ImportReceipt(batchId, newlyInserted,
                batch.selectedLogCount() - newlyInserted, batch.omittedLogCount(), false);
    }
}
