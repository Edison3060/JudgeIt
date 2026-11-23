package io.muzoo.ssc.judgeit.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.EvidenceDisposition;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.repository.ReviewQueueRepository;
import io.muzoo.ssc.judgeit.repository.ReviewQueueRepository.Item;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.dao.DataAccessException;

public final class ReviewQueueService {
    public record Page(List<Item> items, UUID nextAfter) {}

    private final TenantGuard tenants;
    private final ReviewQueueRepository queue;

    public ReviewQueueService(TenantGuard tenants, ReviewQueueRepository queue) {
        this.tenants = Objects.requireNonNull(tenants);
        this.queue = Objects.requireNonNull(queue);
    }

    public Page list(TrustedScope scope, String token, String filter, UUID after, int size) {
        tenants.require(token, Action.READ_SOURCE_EVIDENCE, resource(scope));
        if (size < 1 || size > 100) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            var rows = queue.list(scope, filter == null ? null : disposition(filter), after, size + 1);
            if (rows.size() <= size) {
                return new Page(List.copyOf(rows), null);
            }
            return new Page(List.copyOf(rows.subList(0, size)), rows.get(size - 1).sourceLogId());
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public void record(TrustedScope scope, String token, UUID sourceLogId, String state, int expectedRevision) {
        var actor = tenants.requireIdentity(token, Action.REVIEW_FINDING, resource(scope));
        if (sourceLogId == null || state == null || expectedRevision < 0 || expectedRevision == Integer.MAX_VALUE) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            if (!queue.append(scope, sourceLogId, disposition(state), expectedRevision, actor.userId())) {
                throw new ApiException(ApiErrorKind.CONFLICT);
            }
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    private static Resource resource(TrustedScope scope) {
        return new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false);
    }

    private static EvidenceDisposition disposition(String state) {
        try {
            return EvidenceDisposition.valueOf(state);
        } catch (IllegalArgumentException failure) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }
}
