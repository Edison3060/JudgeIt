package io.muzoo.ssc.judgeit.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.ingest.LegacyPLogItParser;
import io.muzoo.ssc.judgeit.ingest.LegacyPLogItParser.StagedImport;
import io.muzoo.ssc.judgeit.repository.ImportRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.ImportReceipt;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;

public final class ImportService {
    public record SourceReference(UUID sourceLogId, boolean missingAttachmentBytes) {}

    public record UploadReceipt(String sourceEngagementId, ImportReceipt counts,
                                List<SourceReference> sources) {
        public UploadReceipt {
            sources = List.copyOf(sources);
        }
    }

    private final LegacyPLogItParser parser;
    private final ImportRepository journal;

    public ImportService(LegacyPLogItParser parser, ImportRepository journal) {
        this.parser = Objects.requireNonNull(parser);
        this.journal = Objects.requireNonNull(journal);
    }

    public ImportReceipt importOffline(byte[] sourceFile, TrustedScope serverResolvedScope) {
        Objects.requireNonNull(serverResolvedScope);
        return journal.record(serverResolvedScope, parser.stage(sourceFile));
    }

    public UploadReceipt importUpload(byte[] sourceFile, TrustedScope scope, long expectedProducerId) {
        StagedImport batch = parser.stage(sourceFile);
        if (batch.sourceEngagementId() != expectedProducerId) {
            throw new IllegalArgumentException("SOURCE_ENGAGEMENT_MISMATCH");
        }
        List<SourceReference> sources = batch.logs().stream()
                .map(log -> new SourceReference(log.sourceLogId(), !log.attachmentFilenames().isEmpty()))
                .toList();
        return new UploadReceipt(Long.toString(batch.sourceEngagementId()),
                journal.record(scope, batch), sources);
    }
}
