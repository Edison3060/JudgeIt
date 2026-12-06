package io.muzoo.ssc.rescore;

import io.muzoo.ssc.rescore.security.CredentialAuthenticator;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class SessionLifecycleTest {
    private static final UUID USER_A = UUID.fromString("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee");
    private static final UUID ORG_A = UUID.fromString("11111111-1111-4111-8111-111111111111");

    @Test
    void validSignInResolveRotateAndLogoutUseServerIdentity() {
        SessionRegistry sessions = new SessionRegistry(
                Clock.fixed(Instant.parse("2026-11-09T00:00:00Z"), ZoneOffset.UTC),
                Duration.ofMinutes(30));
        String hash = new BCryptPasswordEncoder(12).encode("synthetic-correct-password");
        CredentialAuthenticator authenticator = new CredentialAuthenticator(
                name -> "synthetic-auditor".equals(name)
                        ? new CredentialAuthenticator.Account(USER_A, ORG_A, hash, true)
                        : null,
                sessions);
        SessionRegistry.Ticket issued = authenticator.signIn("synthetic-auditor", "synthetic-correct-password");
        assertEquals(43, issued.token().length());
        assertEquals(Instant.parse("2026-11-09T00:30:00Z"), issued.expiresAt());
        assertEquals(new SessionRegistry.Identity(USER_A, ORG_A),
                sessions.resolve(issued.token()).orElseThrow());
        assertEquals(1, sessions.activeCount());
        SessionRegistry.Ticket refreshed = sessions.rotate(issued.token());
        assertNotEquals(issued.token(), refreshed.token());
        assertTrue(sessions.resolve(issued.token()).isEmpty());
        assertEquals(USER_A, sessions.resolve(refreshed.token()).orElseThrow().userId());
        assertEquals(1, sessions.activeCount());
        assertTrue(sessions.revoke(refreshed.token()));
        assertFalse(sessions.revoke(refreshed.token()));
        assertTrue(sessions.resolve(refreshed.token()).isEmpty());
        assertEquals(0, sessions.activeCount());
    }

    @Test
    void wrongPasswordMissingUserDisabledAccountAndReplaysRemainDenied() {
        java.util.concurrent.atomic.AtomicReference<Instant> time =
                new java.util.concurrent.atomic.AtomicReference<>(Instant.parse("2026-11-09T00:00:00Z"));
        Clock clock = new Clock() {
            @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(java.time.ZoneId zone) { return this; }
            @Override public Instant instant() { return time.get(); }
        };
        SessionRegistry sessions = new SessionRegistry(clock, Duration.ofMinutes(30));
        String hash = new BCryptPasswordEncoder(12).encode("synthetic-correct-password");
        CredentialAuthenticator accounts = new CredentialAuthenticator(name -> {
            if ("active".equals(name)) {
                return new CredentialAuthenticator.Account(USER_A, ORG_A, hash, true);
            }
            if ("disabled".equals(name)) {
                return new CredentialAuthenticator.Account(USER_A, ORG_A, hash, false);
            }
            return null;
        }, sessions);
        SecurityException wrong = assertThrows(SecurityException.class,
                () -> accounts.signIn("active", "wrong-password"));
        SecurityException unknown = assertThrows(SecurityException.class,
                () -> accounts.signIn("missing", "wrong-password"));
        SecurityException inactive = assertThrows(SecurityException.class,
                () -> accounts.signIn("disabled", "synthetic-correct-password"));
        assertEquals("UNAUTHENTICATED", wrong.getMessage());
        assertEquals(wrong.getMessage(), unknown.getMessage());
        assertEquals(wrong.getMessage(), inactive.getMessage());
        assertEquals(0, sessions.activeCount());
        assertTrue(sessions.resolve("attacker-forged-token").isEmpty());
        SessionRegistry.Ticket valid = accounts.signIn("active", "synthetic-correct-password");
        assertTrue(sessions.resolve(valid.token() + "a").isEmpty());
        SessionRegistry.Ticket rotated = sessions.rotate(valid.token());
        assertTrue(sessions.resolve(valid.token()).isEmpty());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> sessions.rotate(valid.token())).getMessage());
        time.set(Instant.parse("2026-11-09T00:30:00Z"));
        assertTrue(sessions.resolve(rotated.token()).isEmpty());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> sessions.rotate(rotated.token())).getMessage());
        assertFalse(sessions.revoke(rotated.token()));
        assertEquals(0, sessions.activeCount());
    }

    @Test
    void capacityLimitFailsClosedWithoutEvictingValidIdentity() {
        SessionRegistry sessions = new SessionRegistry(
                Clock.fixed(Instant.parse("2026-11-09T00:00:00Z"), ZoneOffset.UTC),
                Duration.ofMinutes(30), new java.security.SecureRandom(), 1);
        SessionRegistry.Identity subject = new SessionRegistry.Identity(USER_A, ORG_A);
        SessionRegistry.Ticket first = sessions.issue(subject);
        assertEquals("SESSION_CAPACITY", assertThrows(IllegalStateException.class,
                () -> sessions.issue(subject)).getMessage());
        assertEquals(subject, sessions.resolve(first.token()).orElseThrow());
    }
}
