package io.muzoo.ssc.judgeit.domain;

import java.time.Instant;
import java.util.UUID;

public record FindingPriority(Level previousPriority, Level priority, String rationale, UUID recordedBy,
                              long findingRevision, Instant recordedAt) {
    public enum Level { LOW, MEDIUM, HIGH, CRITICAL }
}
