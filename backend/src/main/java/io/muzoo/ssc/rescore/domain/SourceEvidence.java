package io.muzoo.ssc.rescore.domain;

import java.util.List;
import java.util.UUID;

public record SourceEvidence(UUID sourceLogId, String title, String target, String description,
                             String result, String codeBlock, String codeLanguage, String createdAt,
                             String reviewState, List<String> attachmentFilenames,
                             Provenance provenance) {
    public SourceEvidence {
        attachmentFilenames = List.copyOf(attachmentFilenames);
    }

    public record Provenance(String issuerNamespace, String sourceEngagementId, UUID firstBatchId,
                             String fileSha256, String logSha256) {}
}
