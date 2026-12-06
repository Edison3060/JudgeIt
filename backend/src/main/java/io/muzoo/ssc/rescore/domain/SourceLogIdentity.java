package io.muzoo.ssc.rescore.domain;

import java.util.Objects;
import java.util.UUID;

public record SourceLogIdentity(
        UUID organizationId, UUID clientId, UUID engagementId,
        String issuerNamespace, UUID sourceLogId) {
    public SourceLogIdentity {
        Objects.requireNonNull(organizationId);
        Objects.requireNonNull(clientId);
        Objects.requireNonNull(engagementId);
        Objects.requireNonNull(sourceLogId);
        if (issuerNamespace == null
                || !issuerNamespace.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,79}")) {
            throw new IllegalArgumentException("INVALID_ISSUER_NAMESPACE");
        }
    }
}
