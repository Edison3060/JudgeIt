package io.muzoo.ssc.judgeit.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import io.muzoo.ssc.judgeit.domain.FindingReference;
import io.muzoo.ssc.judgeit.domain.FindingReference.Recorded;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.repository.FindingRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;

public final class FindingReferenceService {
    private final TenantGuard tenants;
    private final FindingRepository findings;
    private final Clock clock;

    public FindingReferenceService(TenantGuard tenants, FindingRepository findings, Clock clock) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
        this.clock = Objects.requireNonNull(clock);
    }

    public Recorded add(TrustedScope scope, String token, UUID findingId, long expectedRevision,
                        FindingReference.Type type, String identifier, String link, LocalDate verifiedOn) {
        var actor = FindingService.authorize(tenants, scope, token, Action.REVIEW_FINDING);
        if (findingId == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE
                || verifiedOn == null || verifiedOn.isBefore(LocalDate.of(1900, 1, 1))
                || verifiedOn.isAfter(LocalDate.now(clock))) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        FindingReference reference;
        try {
            reference = new FindingReference(type, identifier, link, verifiedOn);
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return findings.addReference(scope, findingId, expectedRevision, reference, actor.userId())
                    .orElseThrow(() -> new ApiException(findings.find(scope, findingId).isPresent()
                            ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
        } catch (DuplicateKeyException duplicate) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        } catch (DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public List<Recorded> list(TrustedScope scope, String token, UUID findingId) {
        FindingService.authorize(tenants, scope, token, Action.REVIEW_FINDING);
        if (findingId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            if (findings.find(scope, findingId).isEmpty()) {
                throw new ApiException(ApiErrorKind.NOT_FOUND);
            }
            return List.copyOf(findings.references(scope, findingId));
        } catch (DataAccessException | IllegalArgumentException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }
}
