package io.muzoo.ssc.rescore.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class SessionRegistry {
    public record Identity(UUID userId, UUID organizationId) {
        public Identity {
            Objects.requireNonNull(userId, "userId");
            Objects.requireNonNull(organizationId, "organizationId");
        }
    }

    public record Ticket(String token, Instant expiresAt) {}

    private record Stored(Identity identity, Instant expiresAt) {}

    private final Map<String, Stored> entries = new HashMap<>();
    private final Clock clock;
    private final Duration lifetime;
    private final SecureRandom random;
    private final int capacity;

    public SessionRegistry(Clock clock, Duration lifetime) {
        this(clock, lifetime, new SecureRandom(), 10000);
    }

    public SessionRegistry(Clock clock, Duration lifetime, SecureRandom random, int capacity) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.lifetime = Objects.requireNonNull(lifetime, "lifetime");
        this.random = Objects.requireNonNull(random, "random");
        if (lifetime.isNegative() || lifetime.isZero() || lifetime.compareTo(Duration.ofHours(24)) > 0
                || capacity < 1 || capacity > 100000) {
            throw new IllegalArgumentException("INVALID_SESSION_LIMITS");
        }
        this.capacity = capacity;
    }

    public synchronized Ticket issue(Identity identity) {
        Objects.requireNonNull(identity, "identity");
        evictExpired();
        if (entries.size() >= capacity) {
            throw new IllegalStateException("SESSION_CAPACITY");
        }
        byte[] bytes = new byte[32];
        String token;
        String fingerprint;
        do {
            random.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            fingerprint = fingerprint(token);
        } while (entries.containsKey(fingerprint));
        Instant expiresAt = clock.instant().plus(lifetime);
        entries.put(fingerprint, new Stored(identity, expiresAt));
        return new Ticket(token, expiresAt);
    }

    public synchronized Optional<Identity> resolve(String token) {
        String fingerprint = fingerprint(token);
        if (fingerprint == null) {
            return Optional.empty();
        }
        Stored stored = entries.get(fingerprint);
        if (stored == null) {
            return Optional.empty();
        }
        if (!clock.instant().isBefore(stored.expiresAt())) {
            entries.remove(fingerprint);
            return Optional.empty();
        }
        return Optional.of(stored.identity());
    }

    public synchronized Ticket rotate(String token) {
        Identity identity = resolve(token).orElseThrow(() -> new SecurityException("UNAUTHENTICATED"));
        entries.remove(fingerprint(token));
        return issue(identity);
    }

    public synchronized boolean revoke(String token) {
        String fingerprint = fingerprint(token);
        if (fingerprint == null) {
            return false;
        }
        Stored stored = entries.remove(fingerprint);
        return stored != null && clock.instant().isBefore(stored.expiresAt());
    }

    public synchronized int activeCount() {
        evictExpired();
        return entries.size();
    }

    private void evictExpired() {
        Instant now = clock.instant();
        Iterator<Stored> iterator = entries.values().iterator();
        while (iterator.hasNext()) {
            if (!now.isBefore(iterator.next().expiresAt())) {
                iterator.remove();
            }
        }
    }

    private static String fingerprint(String token) {
        if (token == null || token.length() != 43) {
            return null;
        }
        for (int i = 0; i < token.length(); i++) {
            char character = token.charAt(i);
            if (!((character >= 'A' && character <= 'Z') || (character >= 'a' && character <= 'z')
                    || (character >= '0' && character <= '9') || character == '_' || character == '-')) {
                return null;
            }
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA256_UNAVAILABLE", error);
        }
    }
}
