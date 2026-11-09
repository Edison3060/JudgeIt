package io.muzoo.ssc.judgeit;

import io.muzoo.ssc.judgeit.security.CredentialAuthenticator;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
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
}
