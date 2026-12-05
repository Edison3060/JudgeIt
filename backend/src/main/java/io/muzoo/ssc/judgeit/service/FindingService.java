package io.muzoo.ssc.judgeit.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.Finding.DraftText;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.FindingRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;

public final class FindingService {
    public record Page(List<Finding> items, UUID nextAfter) {}

    private final TenantGuard tenants;
    private final FindingRepository findings;

    public FindingService(TenantGuard tenants, FindingRepository findings) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
    }

    public Finding create(TrustedScope scope, String token, UUID requestId, UUID sourceLogId, DraftText text) {
        var actor = authorize(scope, token);
        if (requestId == null || sourceLogId == null || text == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        UUID id = UUID.randomUUID();
        try {
            if (!findings.insert(scope, id, actor.userId(), requestId, sourceLogId, text)) {
                throw new ApiException(ApiErrorKind.NOT_FOUND);
            }
            var identity = new FindingIdentity(scope.organizationId(), scope.clientId(), id);
            return new Finding(identity, text, Finding.Status.DRAFT, 1, List.of(sourceLogId));
        } catch (DuplicateKeyException duplicate) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public Finding read(TrustedScope scope, String token, UUID findingId) {
        authorize(scope, token);
        if (findingId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return findings.find(scope, findingId).orElseThrow(() -> new ApiException(ApiErrorKind.NOT_FOUND));
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public Page list(TrustedScope scope, String token, UUID after, int size) {
        authorize(scope, token);
        if (size < 1 || size > 100) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            var rows = findings.list(scope, after, size + 1);
            if (rows.size() <= size) {
                return new Page(List.copyOf(rows), null);
            }
            return new Page(List.copyOf(rows.subList(0, size)), rows.get(size - 1).identity().findingId());
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public Finding edit(TrustedScope scope, String token, UUID findingId, long expectedRevision, DraftText text) {
        authorize(scope, token);
        if (findingId == null || text == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return findings.edit(scope, findingId, expectedRevision, text).orElseThrow(() ->
                    new ApiException(findings.find(scope, findingId).isPresent()
                            ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    private SessionRegistry.Identity authorize(TrustedScope scope, String token) {
        return authorize(tenants, scope, token, Action.REVIEW_FINDING);
    }

    static SessionRegistry.Identity authorize(TenantGuard tenants, TrustedScope scope, String token, Action action) {
        if (scope == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        var resource = new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false);
        try {
            return tenants.requireIdentity(token, action, resource);
        } catch (SecurityException denied) {
            throw new ApiException("UNAUTHENTICATED".equals(denied.getMessage())
                    ? ApiErrorKind.UNAUTHENTICATED : ApiErrorKind.FORBIDDEN);
        }
    }
}
