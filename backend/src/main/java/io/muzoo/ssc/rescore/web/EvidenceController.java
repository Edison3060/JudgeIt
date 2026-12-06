package io.muzoo.ssc.rescore.web;

import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.SourceEvidence;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Resource;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;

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
