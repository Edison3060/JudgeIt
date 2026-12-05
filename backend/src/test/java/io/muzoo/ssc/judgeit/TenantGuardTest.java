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

    @Test
    void foreignTenantTamperedHandleWrongGrantsAndPrivilegeEscalationFailClosed() {
        SessionRegistry sessions = registry();
        AccessPolicy.Principal aMember = new AccessPolicy.Principal(
                ORG_A, AccessPolicy.Role.AUDITOR, Set.of(CLIENT_A), Set.of(ENGAGEMENT_A));
        TenantGuard guard = new TenantGuard(sessions, user -> USER_A.equals(user) ? aMember : null);
        String token = sessions.issue(new SessionRegistry.Identity(USER_A, ORG_A)).token();
        AccessPolicy.Resource a = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_A, false);
        AccessPolicy.Resource b = new AccessPolicy.Resource(ORG_B, CLIENT_B, ENGAGEMENT_B, false);
        AccessPolicy.Resource foreignClient = new AccessPolicy.Resource(ORG_A, CLIENT_B, ENGAGEMENT_B, false);
        AccessPolicy.Resource foreignEngagement = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_B, false);
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> guard.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, b)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> guard.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, foreignClient)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> guard.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, foreignEngagement)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> guard.require(token, AccessPolicy.Action.APPROVE_REPORT, a)).getMessage());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> guard.require(token + "a", AccessPolicy.Action.READ_SOURCE_EVIDENCE, a)).getMessage());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> guard.require(null, AccessPolicy.Action.READ_SOURCE_EVIDENCE, a)).getMessage());
        assertThrows(IllegalArgumentException.class, () -> UUID.fromString("42"));
        assertEquals(1, sessions.activeCount());
        assertSame(aMember, guard.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, a));
    }

    @Test
    void missingOrCrossOrganizationMemberCannotTurnSessionIntoAuthority() {
        SessionRegistry sessions = registry();
        String token = sessions.issue(new SessionRegistry.Identity(USER_A, ORG_A)).token();
        AccessPolicy.Resource a = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_A, false);
        TenantGuard absent = new TenantGuard(sessions, ignored -> null);
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> absent.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, a)).getMessage());
        AccessPolicy.Principal forgedMembership = new AccessPolicy.Principal(
                ORG_B, AccessPolicy.Role.LEAD_AUDITOR, Set.of(CLIENT_A), Set.of(ENGAGEMENT_A));
        TenantGuard mismatched = new TenantGuard(sessions, ignored -> forgedMembership);
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> mismatched.require(token, AccessPolicy.Action.READ_SOURCE_EVIDENCE, a)).getMessage());
        assertEquals(1, sessions.activeCount());
    }
    @Test
    void allRolesMatchCurrentActionMatrixForScopedAndForeignResources() {
        var expected = java.util.Map.of(
                AccessPolicy.Role.AUDITOR, Set.of(AccessPolicy.Action.IMPORT_EVIDENCE,
                        AccessPolicy.Action.READ_SOURCE_EVIDENCE, AccessPolicy.Action.REVIEW_FINDING,
                        AccessPolicy.Action.SCORE_FINDING, AccessPolicy.Action.READ_FINAL_REPORT),
                AccessPolicy.Role.LEAD_AUDITOR, Set.of(AccessPolicy.Action.IMPORT_EVIDENCE,
                        AccessPolicy.Action.READ_SOURCE_EVIDENCE, AccessPolicy.Action.REVIEW_FINDING,
                        AccessPolicy.Action.FINALIZE_FINDING, AccessPolicy.Action.SCORE_FINDING,
                        AccessPolicy.Action.APPROVE_REPORT, AccessPolicy.Action.READ_FINAL_REPORT,
                        AccessPolicy.Action.EXPORT_REMEDIATION, AccessPolicy.Action.OVERRIDE_FINDING_PRIORITY),
                AccessPolicy.Role.VIEWER, Set.of(AccessPolicy.Action.READ_FINAL_REPORT),
                AccessPolicy.Role.CLIENT_VIEWER, Set.of(AccessPolicy.Action.READ_FINAL_REPORT),
                AccessPolicy.Role.ADMINISTRATOR, Set.of(AccessPolicy.Action.MANAGE_MEMBERSHIPS));
        var owned = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_A, true);
        var outsideGrants = java.util.List.of(
                new AccessPolicy.Resource(ORG_A, CLIENT_B, ENGAGEMENT_A, true),
                new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_B, true));
        var foreign = new AccessPolicy.Resource(ORG_B, CLIENT_A, ENGAGEMENT_A, true);
        var draft = new AccessPolicy.Resource(ORG_A, CLIENT_A, ENGAGEMENT_A, false);
        var sessions = registry();
        String token = sessions.issue(new SessionRegistry.Identity(USER_A, ORG_A)).token();

        for (AccessPolicy.Role role : AccessPolicy.Role.values()) {
            var principal = new AccessPolicy.Principal(ORG_A, role, Set.of(CLIENT_A), Set.of(ENGAGEMENT_A));
            var guard = new TenantGuard(sessions, user -> USER_A.equals(user) ? principal : null);
            for (AccessPolicy.Action action : AccessPolicy.Action.values()) {
                String label = role + " " + action;
                if (expected.get(role).contains(action)) {
                    assertSame(principal, guard.require(token, action, owned), label);
                } else {
                    assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                            () -> guard.require(token, action, owned), label).getMessage());
                }
                assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                        () -> guard.require(token, action, foreign), label).getMessage());
                if (action != AccessPolicy.Action.MANAGE_MEMBERSHIPS || role != AccessPolicy.Role.ADMINISTRATOR) {
                    for (var resource : outsideGrants) {
                        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                                () -> guard.require(token, action, resource), label).getMessage());
                    }
                }
            }
            assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                    () -> guard.require(token, AccessPolicy.Action.READ_FINAL_REPORT, draft)).getMessage());
        }
    }
}
