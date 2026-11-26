package io.muzoo.ssc.judgeit.sla;

import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry.Identity;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.sla.SlaExceptionStore.Assignment;
import io.muzoo.ssc.judgeit.sla.SlaExceptionStore.Change;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
import org.springframework.dao.DataAccessException;

final class SlaExceptionService {
    private final TenantGuard tenants;
    private final SlaExceptionStore store;
    private final Clock clock;

    SlaExceptionService(TenantGuard tenants, SlaExceptionStore store, Clock clock) {
        this.tenants = Objects.requireNonNull(tenants);
        this.store = Objects.requireNonNull(store);
        this.clock = Objects.requireNonNull(clock);
    }

    Assignment read(TrustedScope scope, String token, UUID findingId) {
        authorize(scope, token, Action.FINALIZE_FINDING);
        return current(scope, findingId);
    }

    Assignment readForExport(TrustedScope scope, String token, UUID findingId) {
        authorize(scope, token, Action.EXPORT_REMEDIATION);
        return current(scope, findingId);
    }

    Change extend(TrustedScope scope, String token, UUID findingId, long expectedRevision,
                  Instant dueAt, String rationale) {
        var actor = authorize(scope, token, Action.FINALIZE_FINDING);
        if (expectedRevision < 0 || expectedRevision == Long.MAX_VALUE || dueAt == null
                || dueAt.getNano() % 1000 != 0 || rationale == null || rationale.length() > 1000
                || rationale.isBlank() || rationale.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("INVALID_SLA_EXTENSION");
        }
        var assignment = current(scope, findingId);
        if (assignment.revision() != expectedRevision) {
            throw new IllegalArgumentException("SLA_REVISION_CONFLICT");
        }
        if (!dueAt.isAfter(assignment.dueAt()) || dueAt.isAfter(Instant.parse("9999-12-31T23:59:59Z"))) {
            throw new IllegalArgumentException("INVALID_SLA_EXTENSION");
        }
        var change = new Change(expectedRevision + 1, assignment.dueAt(), dueAt, actor.userId(),
                rationale.strip(), clock.instant().truncatedTo(ChronoUnit.MICROS));
        try {
            if (!store.append(scope, findingId, change)) {
                throw new IllegalArgumentException("SLA_REVISION_CONFLICT");
            }
            return change;
        } catch (DataAccessException failure) {
            throw new IllegalStateException("SLA_STORAGE_FAILURE");
        }
    }

    private Assignment current(TrustedScope scope, UUID findingId) {
        if (findingId == null) {
            throw new IllegalArgumentException("INVALID_SLA_FINDING");
        }
        try {
            return store.find(scope, findingId)
                    .orElseThrow(() -> new IllegalArgumentException("SLA_ASSIGNMENT_NOT_FOUND"));
        } catch (DataAccessException failure) {
            throw new IllegalStateException("SLA_STORAGE_FAILURE");
        }
    }

    private Identity authorize(TrustedScope scope, String token, Action action) {
        if (scope == null) {
            throw new IllegalArgumentException("INVALID_SLA_SCOPE");
        }
        var resource = new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false);
        return tenants.requireIdentity(token, action, resource);
    }
}
