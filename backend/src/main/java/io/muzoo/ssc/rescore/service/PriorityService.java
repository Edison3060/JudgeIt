package io.muzoo.ssc.rescore.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.FindingPriority;
import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.repository.FindingRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;

public final class PriorityService {
    private static final Logger LOG = LoggerFactory.getLogger(PriorityService.class);

    private final TenantGuard tenants;
    private final FindingRepository findings;

    public PriorityService(TenantGuard tenants, FindingRepository findings) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
    }

    public FindingPriority set(TrustedScope scope, String token, UUID findingId, long expectedRevision,
                               Level priority, String rationale) {
        try {
            var actor = FindingService.authorize(tenants, scope, token, Action.OVERRIDE_FINDING_PRIORITY);
            if (findingId == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE
                    || priority == null || rationale == null || rationale.length() > 1000 || rationale.isBlank()
                    || rationale.codePoints().anyMatch(Character::isISOControl)) {
                throw new ApiException(ApiErrorKind.BAD_REQUEST);
            }
            return findings.recordPriority(scope, findingId, expectedRevision, priority, rationale.strip(), actor.userId())
                    .orElseThrow(() -> new ApiException(findings.find(scope, findingId).isPresent()
                            ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
        } catch (ApiException rejected) {
            LOG.warn("finding_priority_change_rejected outcome={}", rejected.kind());
            throw rejected;
        } catch (DataAccessException failure) {
            LOG.error("finding_priority_change_rejected outcome={}", ApiErrorKind.INTERNAL_ERROR);
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public List<FindingPriority> history(TrustedScope scope, String token, UUID findingId, Long before, int limit) {
        FindingService.authorize(tenants, scope, token, Action.OVERRIDE_FINDING_PRIORITY);
        if (findingId == null || (before != null && before < 1) || limit < 1 || limit > 100) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            if (findings.find(scope, findingId).isEmpty()) {
                throw new ApiException(ApiErrorKind.NOT_FOUND);
            }
            return List.copyOf(findings.priorityHistory(scope, findingId, before, limit));
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }
}
