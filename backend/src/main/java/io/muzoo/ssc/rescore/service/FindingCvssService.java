package io.muzoo.ssc.rescore.service;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.CvssAssessment.Recorded;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.repository.FindingRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.scoring.CvssCalculator;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.dao.DataAccessException;

public final class FindingCvssService {
    private final TenantGuard tenants;
    private final FindingRepository findings;
    private final CvssCalculator calculator = new CvssCalculator();

    public FindingCvssService(TenantGuard tenants, FindingRepository findings) {
        this.tenants = Objects.requireNonNull(tenants);
        this.findings = Objects.requireNonNull(findings);
    }

    public Recorded save(TrustedScope scope, String token, UUID findingId, long expectedRevision, String vector) {
        var actor = FindingService.authorize(tenants, scope, token, Action.REVIEW_FINDING);
        if (findingId == null || expectedRevision < 1 || expectedRevision == Long.MAX_VALUE) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        CvssAssessment assessment;
        try {
            assessment = calculator.calculate(vector);
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        } catch (IllegalStateException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
        try {
            return findings.recordCvss(scope, findingId, expectedRevision, actor.userId(), assessment)
                    .orElseThrow(() -> new ApiException(findings.find(scope, findingId).isPresent()
                            ? ApiErrorKind.CONFLICT : ApiErrorKind.NOT_FOUND));
        } catch (IllegalArgumentException | DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }

    public Optional<Recorded> current(TrustedScope scope, String token, UUID findingId) {
        FindingService.authorize(tenants, scope, token, Action.REVIEW_FINDING);
        if (findingId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            if (findings.find(scope, findingId).isEmpty()) {
                throw new ApiException(ApiErrorKind.NOT_FOUND);
            }
            return findings.currentCvss(scope, findingId);
        } catch (IllegalArgumentException | DataAccessException failure) {
            throw new ApiException(ApiErrorKind.INTERNAL_ERROR);
        }
    }
}
