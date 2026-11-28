package io.muzoo.ssc.judgeit.security;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class SessionMutationGate {
    public enum Kind { JSON, UPLOAD }

    public record Accepted(SessionRegistry.Identity identity, byte[] payload) {
        public Accepted {
            Objects.requireNonNull(identity, "identity");
            payload = Objects.requireNonNull(payload, "payload").clone();
        }

        @Override
        public byte[] payload() {
            return payload.clone();
        }
    }

    private record Window(Instant expiresAt, int attempts) {}

    public static final int MAX_JSON_BYTES = 1_048_576;
    public static final int MAX_UPLOAD_BYTES = 2_097_152;
    public static final int MAX_ATTEMPTS_PER_MINUTE = 8;
    private static final int MAX_ACTORS = 10_000;

    private final SessionRegistry sessions;
    private final Clock clock;
    private final byte[] csrfKey = new byte[32];
    private final Map<SessionRegistry.Identity, Window> counters = new HashMap<>();

    public SessionMutationGate(SessionRegistry sessions, Clock clock) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.clock = Objects.requireNonNull(clock, "clock");
        new SecureRandom().nextBytes(csrfKey);
    }

    public String csrfToken(String sessionToken) {
        sessions.resolve(sessionToken).orElseThrow(() -> new SecurityException("UNAUTHENTICATED"));
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(csrfKey, "HmacSHA256"));
            byte[] digest = mac.doFinal(("judgeit:csrf:s06:" + sessionToken).getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (java.security.GeneralSecurityException error) {
            throw new IllegalStateException("CSRF_CRYPTO_UNAVAILABLE", error);
        }
    }

    public Accepted validate(String sessionToken, String submittedCsrf, String method,
                             Kind kind, String contentType, long declaredBytes,
                             InputStream source) throws IOException {
        int maximumBytes = kind == Kind.JSON ? MAX_JSON_BYTES : MAX_UPLOAD_BYTES;
        return validate(sessionToken, submittedCsrf, method, kind, contentType, declaredBytes,
                maximumBytes, source);
    }

    public Accepted validate(String sessionToken, String submittedCsrf, String method,
                             Kind kind, String contentType, long declaredBytes,
                             int maximumBytes, InputStream source) throws IOException {
        SessionRegistry.Identity identity = sessions.resolve(sessionToken)
                .orElseThrow(() -> new SecurityException("UNAUTHENTICATED"));
        consumeAttempt(identity);
        String expected = csrfToken(sessionToken);
        if (submittedCsrf == null || submittedCsrf.length() != 43
                || !MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                        submittedCsrf.getBytes(StandardCharsets.US_ASCII))) {
            throw new SecurityException("CSRF_INVALID");
        }
        if (!("POST".equals(method) || "PUT".equals(method)
                || "PATCH".equals(method) || "DELETE".equals(method))) {
            throw new IllegalArgumentException("METHOD_NOT_ALLOWED");
        }
        Objects.requireNonNull(kind, "kind");
        String normalized = contentType == null ? "" : contentType.split(";", 2)[0]
                .trim().toLowerCase(Locale.ROOT);
        String required = kind == Kind.JSON ? "application/json" : "application/octet-stream";
        if (!required.equals(normalized)) {
            throw new IllegalArgumentException("UNSUPPORTED_MEDIA_TYPE");
        }
        int limit = Math.min(maximumBytes, kind == Kind.JSON ? MAX_JSON_BYTES : MAX_UPLOAD_BYTES);
        if (limit < 0) {
            throw new IllegalArgumentException("INVALID_BYTE_LIMIT");
        }
        if (declaredBytes < -1L) {
            throw new IllegalArgumentException("LENGTH_MISMATCH");
        }
        if (declaredBytes > limit) {
            throw new IllegalArgumentException("PAYLOAD_TOO_LARGE");
        }
        byte[] bytes = Objects.requireNonNull(source, "source").readNBytes(limit + 1);
        if (bytes.length > limit) {
            throw new IllegalArgumentException("PAYLOAD_TOO_LARGE");
        }
        if (declaredBytes >= 0 && bytes.length != declaredBytes) {
            throw new IllegalArgumentException("LENGTH_MISMATCH");
        }
        return new Accepted(identity, bytes);
    }

    private synchronized void consumeAttempt(SessionRegistry.Identity identity) {
        Instant now = clock.instant();
        Iterator<Map.Entry<SessionRegistry.Identity, Window>> iterator =
                counters.entrySet().iterator();
        while (iterator.hasNext()) {
            if (!now.isBefore(iterator.next().getValue().expiresAt())) {
                iterator.remove();
            }
        }
        Window previous = counters.get(identity);
        if (previous == null) {
            if (counters.size() >= MAX_ACTORS) {
                throw new SecurityException("RATE_LIMITED");
            }
            counters.put(identity, new Window(now.plus(Duration.ofMinutes(1)), 1));
        } else {
            if (previous.attempts() >= MAX_ATTEMPTS_PER_MINUTE) {
                throw new SecurityException("RATE_LIMITED");
            }
            counters.put(identity, new Window(previous.expiresAt(), previous.attempts() + 1));
        }
    }
}
