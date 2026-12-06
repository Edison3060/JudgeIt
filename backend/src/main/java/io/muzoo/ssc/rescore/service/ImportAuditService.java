package io.muzoo.ssc.rescore.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.ingest.LegacyResearchParser.StagedImport;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.AuditEvent;
import io.muzoo.ssc.rescore.repository.ImportRepository.ImportReceipt;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;

public final class ImportAuditService {
    public record SourceReference(UUID sourceLogId, boolean missingAttachmentBytes) {}

    public record AuditReceipt(UUID eventId, UUID actorId, String attemptedAt) {}

    public record UploadReceipt(String sourceEngagementId, ImportReceipt counts,
                                List<SourceReference> sources, AuditReceipt audit) {
        public UploadReceipt {
            sources = List.copyOf(sources);
        }
    }

    private final LegacyResearchParser parser;
    private final ImportRepository journal;
    private final Clock clock;

    public ImportAuditService(LegacyResearchParser parser, ImportRepository journal, Clock clock) {
        this.parser = Objects.requireNonNull(parser);
        this.journal = Objects.requireNonNull(journal);
        this.clock = Objects.requireNonNull(clock);
    }

    public UploadReceipt importUpload(byte[] sourceFile, TrustedScope scope, long expectedProducerId,
                                      UUID sessionActor) {
        StagedImport batch = parser.stage(sourceFile);
        if (batch.sourceEngagementId() != expectedProducerId) {
            throw new IllegalArgumentException("SOURCE_ENGAGEMENT_MISMATCH");
        }
        List<SourceReference> sources = batch.logs().stream()
                .map(log -> new SourceReference(log.sourceLogId(), !log.attachmentFilenames().isEmpty()))
                .toList();
        Instant attemptedAt = clock.instant().truncatedTo(ChronoUnit.MICROS);
        AuditEvent event = new AuditEvent(UUID.randomUUID(), sessionActor, attemptedAt.atOffset(ZoneOffset.UTC));
        ImportReceipt receipt = journal.recordAudited(scope, batch, event);
        return new UploadReceipt(Long.toString(batch.sourceEngagementId()), receipt, sources,
                new AuditReceipt(event.eventId(), event.actorId(), attemptedAt.toString()));
    }
}
