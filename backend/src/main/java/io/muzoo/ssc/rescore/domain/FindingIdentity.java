package io.muzoo.ssc.rescore.domain;

import java.util.Objects;
import java.util.UUID;

public record FindingIdentity(UUID organizationId, UUID clientId, UUID findingId) {
    public FindingIdentity {
        Objects.requireNonNull(organizationId);
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(findingId);
    }
}
