package io.muzoo.ssc.judgeit.security;

import io.muzoo.ssc.judgeit.policy.AccessPolicy;
import java.util.Objects;
import java.util.UUID;

public final class TenantGuard {
    public interface MembershipDirectory {
        AccessPolicy.Principal activeByUserId(UUID userId);
    }

    private final SessionRegistry sessions;
    private final MembershipDirectory memberships;

    public TenantGuard(SessionRegistry sessions, MembershipDirectory memberships) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.memberships = Objects.requireNonNull(memberships, "memberships");
    }

    public AccessPolicy.Principal require(String serverSessionToken, AccessPolicy.Action action,
                                           AccessPolicy.Resource persistedResource) {
        SessionRegistry.Identity identity = sessions.resolve(serverSessionToken)
                .orElseThrow(() -> new SecurityException("UNAUTHENTICATED"));
        AccessPolicy.Principal membership = memberships.activeByUserId(identity.userId());
        if (membership == null
                || !identity.organizationId().equals(membership.organizationId())
                || !AccessPolicy.permits(membership, action, persistedResource)) {
            throw new SecurityException("ACCESS_DENIED");
        }
        return membership;
    }
}
