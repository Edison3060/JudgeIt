package io.muzoo.ssc.judgeit.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.FindingEvidenceRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;

public final class FindingEvidenceService {
    public record Page(List<FindingSourceLink> items, UUID nextAfter) {}

    private final TenantGuard tenants;
    private final FindingEvidenceRepository associations;

    public FindingEvidenceService(TenantGuard tenants, FindingEvidenceRepository associations) {
        this.tenants = Objects.requireNonNull(tenants);
        this.associations = Objects.requireNonNull(associations);
    }

    public void link(TrustedScope scope, String token, UUID findingId, UUID sourceLogId) {
        tenants.require(token, Action.REVIEW_FINDING, resource(scope));
        if (findingId == null || sourceLogId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        var finding = new FindingIdentity(scope.organizationId(), scope.clientId(), findingId);
        var source = new SourceLogIdentity(scope.organizationId(), scope.clientId(), scope.engagementId(),
                scope.issuerNamespace(), sourceLogId);
        try {
            if (!associations.insert(new FindingSourceLink(finding, source))) {
                throw new ApiException(ApiErrorKind.NOT_FOUND);
            }
        } catch (DuplicateKeyException duplicate) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public Page list(TrustedScope scope, String token, UUID findingId, UUID after, int size) {
        tenants.require(token, Action.READ_SOURCE_EVIDENCE, resource(scope));
        if (findingId == null || size < 1 || size > 100) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            var rows = associations.list(scope, findingId, after, size + 1);
            if (rows.size() <= size) {
                return new Page(List.copyOf(rows), null);
            }
            return new Page(List.copyOf(rows.subList(0, size)), rows.get(size - 1).source().sourceLogId());
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    private static Resource resource(TrustedScope scope) {
        return new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false);
    }
}
