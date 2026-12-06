package io.muzoo.ssc.rescore.security;

import java.util.Objects;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class CredentialAuthenticator {
    public interface AccountDirectory {
        Account byLogin(String login);
    }

    public record Account(UUID userId, UUID organizationId, String bcryptHash, boolean active) {
        public Account {
            Objects.requireNonNull(userId, "userId");
            Objects.requireNonNull(organizationId, "organizationId");
            Objects.requireNonNull(bcryptHash, "bcryptHash");
        }
    }

    private final AccountDirectory accounts;
    private final SessionRegistry sessions;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    private final String nonexistentHash = encoder.encode(UUID.randomUUID().toString());

    public CredentialAuthenticator(AccountDirectory accounts, SessionRegistry sessions) {
        this.accounts = Objects.requireNonNull(accounts, "accounts");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
    }

    public SessionRegistry.Ticket signIn(String login, String password) {
        if (login == null || login.isBlank() || login.length() > 254
                || password == null || password.isBlank() || password.length() > 1024) {
            throw new SecurityException("UNAUTHENTICATED");
        }
        Account account = accounts.byLogin(login);
        String storedHash = account == null ? nonexistentHash : account.bcryptHash();
        boolean valid = encoder.matches(password, storedHash);
        if (account == null || !account.active() || !valid) {
            throw new SecurityException("UNAUTHENTICATED");
        }
        return sessions.issue(new SessionRegistry.Identity(account.userId(), account.organizationId()));
    }
}
