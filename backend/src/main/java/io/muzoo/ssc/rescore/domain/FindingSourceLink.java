package io.muzoo.ssc.rescore.domain;

import java.util.Objects;

public record FindingSourceLink(FindingIdentity finding, SourceLogIdentity source) {
    public FindingSourceLink {
        Objects.requireNonNull(finding);
        Objects.requireNonNull(source);
        if (!finding.organizationId().equals(source.organizationId())
                || !finding.clientId().equals(source.clientId())) {
            throw new IllegalArgumentException("CROSS_SCOPE_SOURCE_LINK");
        }
    }
}
