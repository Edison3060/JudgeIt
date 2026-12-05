package io.muzoo.ssc.judgeit.web;

import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.SourceEvidence;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.ImportRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;

public final class EvidenceController {
    private final TenantGuard tenants;
    private final ImportRepository sources;

    public EvidenceController(TenantGuard tenants, ImportRepository sources) {
        this.tenants = Objects.requireNonNull(tenants);
        this.sources = Objects.requireNonNull(sources);
    }

    public SourceEvidence detail(TrustedScope serverScope, String sessionToken, UUID sourceLogId) {
        tenants.require(sessionToken, Action.READ_SOURCE_EVIDENCE, new Resource(
                serverScope.organizationId(), serverScope.clientId(), serverScope.engagementId(), false));
        return sources.findSource(serverScope, sourceLogId)
                .orElseThrow(() -> new ApiException(ApiErrorKind.NOT_FOUND));
    }
}
