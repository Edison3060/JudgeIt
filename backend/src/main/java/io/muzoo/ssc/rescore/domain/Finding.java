package io.muzoo.ssc.rescore.domain;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Finding(FindingIdentity identity, DraftText text, Status status, long revision,
                      List<UUID> sourceLogIds) {
    public enum Status { DRAFT, IN_REVIEW, FINALIZED, WITHDRAWN }

    public record DraftText(String title, String description, String impact, String remediation) {
        public DraftText {
            title = required(title, 256);
            description = required(description, 8000);
            impact = required(impact, 4000);
            remediation = required(remediation, 8000);
        }

        private static String required(String value, int max) {
            if (value == null || value.isBlank() || value.length() > max || value.indexOf(0) >= 0) {
                throw new IllegalArgumentException("INVALID_FINDING_TEXT");
            }
            return value;
        }
    }

    public Finding {
        Objects.requireNonNull(identity);
        Objects.requireNonNull(text);
        Objects.requireNonNull(status);
        if (revision < 1) {
            throw new IllegalArgumentException("INVALID_FINDING_REVISION");
        }
        sourceLogIds = List.copyOf(sourceLogIds);
    }
}
