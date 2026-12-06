package io.muzoo.ssc.rescore.service;

import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.Finding;
import io.muzoo.ssc.rescore.domain.Finding.Status;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.repository.FindingRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.dao.DataAccessException;

public final class FindingReviewService {
    public enum Transition {
        SUBMIT(Status.DRAFT, Status.IN_REVIEW, Action.REVIEW_FINDING),
        FINALIZE(Status.IN_REVIEW, Status.FINALIZED, Action.FINALIZE_FINDING),
        WITHDRAW(Status.IN_REVIEW, Status.WITHDRAWN, Action.FINALIZE_FINDING);

        private final Status from;
        private final Status to;
        private final Action permission;

        Transition(Status from, Status to, Action permission) {
            this.from = from;
            this.to = to;
            this.permission = permission;
        }
    }

    private final TenantGuard tenants;
    private final FindingRepository findings;

    public FindingReviewService(TenantGuard tenants, FindingRepository findings) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
    }

    public Finding transition(TrustedScope scope, String token, UUID findingId, long expectedRevision,
                              Transition requested) {
        if (requested == null || findingId == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        var actor = FindingService.authorize(tenants, scope, token, requested.permission);
        try {
            return findings.transition(scope, findingId, expectedRevision, requested.from, requested.to, actor.userId())
                    .orElseThrow(() -> new ApiException(findings.find(scope, findingId).isPresent()
                            ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }
}
