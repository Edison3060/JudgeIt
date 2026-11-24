package io.muzoo.ssc.judgeit.service;

import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.repository.FindingRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;

public final class FindingDedupService {
    public record GroupingKey(UUID vulnerabilityId, UUID assetId) {
        public GroupingKey {
            Objects.requireNonNull(vulnerabilityId);
            Objects.requireNonNull(assetId);
        }
    }

    public record Observation(SourceLogIdentity source, GroupingKey groupingKey) {
        public Observation {
            Objects.requireNonNull(source);
            Objects.requireNonNull(groupingKey);
        }
    }

    public record Attachment(UUID findingId, long revision) {}

    private final TenantGuard tenants;
    private final FindingRepository findings;

    public FindingDedupService(TenantGuard tenants, FindingRepository findings) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
    }

    public Attachment attach(TrustedScope scope, String token, UUID findingId, long expectedRevision,
                             Observation original, Observation additional) {
        FindingService.authorize(tenants, scope, token, Action.REVIEW_FINDING);
        if (findingId == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE
                || original == null || additional == null || !inScope(scope, original.source())
                || !inScope(scope, additional.source()) || original.source().equals(additional.source())
                || !original.groupingKey().equals(additional.groupingKey())) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            var key = original.groupingKey();
            long revision = findings.attachObservation(scope, findingId, expectedRevision,
                    key.vulnerabilityId(), key.assetId(), original.source().sourceLogId(),
                    additional.source().sourceLogId()).orElseThrow(() ->
                            new ApiException(findings.find(scope, findingId).isPresent()
                                    ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
            return new Attachment(findingId, revision);
        } catch (DuplicateKeyException conflict) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    private static boolean inScope(TrustedScope scope, SourceLogIdentity source) {
        return scope.organizationId().equals(source.organizationId()) && scope.clientId().equals(source.clientId())
                && scope.engagementId().equals(source.engagementId())
                && scope.issuerNamespace().equals(source.issuerNamespace());
    }
}
