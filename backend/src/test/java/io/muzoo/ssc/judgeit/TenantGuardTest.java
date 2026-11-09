package io.muzoo.ssc.judgeit;

import io.muzoo.ssc.judgeit.policy.AccessPolicy;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TenantGuardTest {
    static final UUID USER_A = UUID.fromString("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee");
    static final UUID ORG_A = UUID.fromString("11111111-1111-4111-8111-111111111111");
    static final UUID ORG_B = UUID.fromString("22222222-2222-4222-8222-222222222222");
    static final UUID CLIENT_A = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa");
    static final UUID CLIENT_B = UUID.fromString("cccccccc-cccc-4ccc-8ccc-cccccccccccc");
    static final UUID ENGAGEMENT_A = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb");
    static final UUID ENGAGEMENT_B = UUID.fromString("dddddddd-dddd-4ddd-8ddd-dddddddddddd");

    private SessionRegistry registry() {
        return new SessionRegistry(
                Clock.fixed(Instant.parse("2026-11-09T00:00:00Z"), ZoneOffset.UTC),
                Duration.ofMinutes(30));
    }

    @Test
    void auditorAReadsOnlyAOwnedSourceUnderActiveServerMembership() {
        SessionRegistry sessions = registry();
        AccessPolicy.Principal savedMembership = new AccessPolicy.Principal(
                ORG_A, AccessPolicy.Role.AUDITOR, Set.of(CLIENT_A), Set.of(ENGAGEMENT_A));
        TenantGuard guard = new TenantGuard(sessions,
                user -> USER_A.equals(user) ? savedMembership : null);
        String token = sessions.issue(new SessionRegistry.Identity(USER_A, ORG_A)).token();
        AccessPolicy.Resource sourceA = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_A, false);
        assertSame(savedMembership, guard.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, sourceA));
        assertSame(savedMembership, guard.require(token, AccessPolicy.Action.REVIEW_FINDING, sourceA));
        assertEquals(1, sessions.activeCount());
        assertEquals(USER_A, sessions.resolve(token).orElseThrow().userId());
    }
}
