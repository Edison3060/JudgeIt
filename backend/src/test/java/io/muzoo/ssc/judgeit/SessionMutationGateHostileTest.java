package io.muzoo.ssc.judgeit;

import io.muzoo.ssc.judgeit.security.SessionMutationGate;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionMutationGateHostileTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-11T00:00:00Z"), ZoneOffset.UTC);

    private static SessionRegistry sessions() {
        return new SessionRegistry(CLOCK, Duration.ofMinutes(30));
    }

    @Test
    void missingCsrfTamperingInvalidSessionAndRotationNeverReachSyntheticHandler() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(SessionMutationGateHttpTest.actor()).token();
        String csrf = gate.csrfToken(token);
        try (SessionMutationGateHttpTest.Harness harness = new SessionMutationGateHttpTest.Harness(gate)) {
            assertEquals(403, harness.send("POST", token, null, "application/json", new byte[] {1}).statusCode());
            assertEquals(403, harness.send("PUT", token, csrf + "a", "application/json", new byte[] {1}).statusCode());
            assertEquals(401, harness.send("POST", null, csrf, "application/json", new byte[] {1}).statusCode());
            assertEquals(0, harness.accepted.get());
            String replacement = sessions.rotate(token).token();
            assertEquals(401, harness.send("POST", token, csrf, "application/json", new byte[] {1}).statusCode());
            assertEquals(403, harness.send("POST", replacement, csrf, "application/json", new byte[] {1}).statusCode());
            assertEquals(0, harness.accepted.get());
        }
    }

    @Test
    void actualStreamExceedsBoundRegardlessOfHeaderAndBadMediaLengthMethodsFailClosed() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(SessionMutationGateHttpTest.actor()).token();
        String csrf = gate.csrfToken(token);
        byte[] oversized = new byte[SessionMutationGate.MAX_JSON_BYTES + 1];
        assertEquals("PAYLOAD_TOO_LARGE", assertThrows(IllegalArgumentException.class,
                () -> gate.validate(token, csrf, "POST", SessionMutationGate.Kind.JSON, "application/json", -1,
                        new ByteArrayInputStream(oversized))).getMessage());
        byte[] oversizedFile = new byte[SessionMutationGate.MAX_UPLOAD_BYTES + 1];
        assertEquals("PAYLOAD_TOO_LARGE", assertThrows(IllegalArgumentException.class,
                () -> gate.validate(token, csrf, "PUT", SessionMutationGate.Kind.UPLOAD,
                        "application/octet-stream", 1, new ByteArrayInputStream(oversizedFile))).getMessage());
        assertEquals("LENGTH_MISMATCH", assertThrows(IllegalArgumentException.class,
                () -> gate.validate(token, csrf, "PUT", SessionMutationGate.Kind.JSON,
                        "application/json", 9, new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)))).getMessage());
        assertEquals("UNSUPPORTED_MEDIA_TYPE", assertThrows(IllegalArgumentException.class,
                () -> gate.validate(token, csrf, "POST", SessionMutationGate.Kind.JSON,
                        "text/html", 2, new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)))).getMessage());
        assertEquals("METHOD_NOT_ALLOWED", assertThrows(IllegalArgumentException.class,
                () -> gate.validate(token, csrf, "GET", SessionMutationGate.Kind.JSON,
                        "application/json", 2, new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)))).getMessage());
        assertEquals(1, sessions.activeCount());
    }

    @Test
    void nineRapidAttemptsYield429BeforeHandlerAndOtherSessionsCannotResetActorBudget() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(SessionMutationGateHttpTest.actor()).token();
        String csrf = gate.csrfToken(token);
        try (SessionMutationGateHttpTest.Harness harness = new SessionMutationGateHttpTest.Harness(gate)) {
            for (int i = 0; i < SessionMutationGate.MAX_ATTEMPTS_PER_MINUTE; i++) {
                assertEquals(204, harness.send("POST", token, csrf, "application/octet-stream",
                        new byte[] {42}).statusCode());
            }
            String secondToken = sessions.issue(SessionMutationGateHttpTest.actor()).token();
            String secondCsrf = gate.csrfToken(secondToken);
            var ninth = harness.send("POST", secondToken, secondCsrf, "application/octet-stream",
                    new byte[] {42});
            assertEquals(429, ninth.statusCode());
            assertEquals("RATE_LIMITED", ninth.body());
            assertEquals(SessionMutationGate.MAX_ATTEMPTS_PER_MINUTE, harness.accepted.get());
            assertFalse(ninth.body().contains("42"));
        }
        assertEquals(2, sessions.activeCount());
    }
}
