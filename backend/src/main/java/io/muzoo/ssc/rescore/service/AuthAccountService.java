package io.muzoo.ssc.rescore.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.security.DatabaseUserDetailsService;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthAccountService {

    private static final List<Map.Entry<String, Integer>> DEFAULT_SLA_DAYS = List.of(
            Map.entry("CRITICAL", 7),
            Map.entry("HIGH", 30),
            Map.entry("MEDIUM", 60),
            Map.entry("LOW", 90));

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final DatabaseUserDetailsService userDetailsService;

    public AuthAccountService(
            JdbcTemplate jdbc,
            PasswordEncoder passwordEncoder,
            DatabaseUserDetailsService userDetailsService) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public boolean register(String email, String displayName, String password, String organizationName) {
        String normalizedEmail = validateEmail(email);
        String cleanDisplayName = validateRequiredText(displayName, 1, 120);
        validatePassword(password);
        String cleanOrgName = (organizationName == null || organizationName.isBlank())
                ? cleanDisplayName + " Workspace"
                : validateRequiredText(organizationName, 1, 160);

        Long existing = jdbc.queryForObject(
                "SELECT count(*) FROM users WHERE lower(email) = lower(?)",
                Long.class,
                normalizedEmail);
        if (existing != null && existing > 0) {
            return false;
        }

        UUID userId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();
        UUID engagementId = UUID.randomUUID();

        jdbc.update(
                "INSERT INTO users (user_id, email, display_name, password_hash, enabled) VALUES (?, ?, ?, ?, TRUE)",
                userId,
                normalizedEmail,
                cleanDisplayName,
                passwordEncoder.encode(password));
        jdbc.update(
                "INSERT INTO organizations (organization_id, name) VALUES (?, ?)",
                orgId,
                cleanOrgName);
        jdbc.update(
                "INSERT INTO user_memberships (user_id, organization_id, role, active) VALUES (?, ?, 'ADMIN', TRUE)",
                userId,
                orgId);
        jdbc.update(
                "INSERT INTO clients (organization_id, client_id, name) VALUES (?, ?, 'Default Client')",
                orgId,
                clientId);
        jdbc.update(
                """
                INSERT INTO engagements (organization_id, client_id, engagement_id, name, issuer_namespace)
                VALUES (?, ?, ?, 'Initial Engagement', 'research')
                """,
                orgId,
                clientId,
                engagementId);
        seedDefaultSlaPolicies(orgId, clientId);
        return true;
    }

    public AuthenticatedUser requireActiveUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ApiException(ApiErrorKind.FORBIDDEN);
        }
        if (!(authentication.getPrincipal() instanceof AuthenticatedUser principal)) {
            throw new ApiException(ApiErrorKind.FORBIDDEN);
        }
        return userDetailsService.findActiveByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(ApiErrorKind.FORBIDDEN));
    }

    void seedDefaultSlaPolicies(UUID orgId, UUID clientId) {
        for (Map.Entry<String, Integer> entry : DEFAULT_SLA_DAYS) {
            jdbc.update(
                    """
                    INSERT INTO sla_policy_versions (
                        organization_id, client_id, version, start_event, priority, time_basis, timezone, days
                    ) VALUES (?, ?, 1, 'FINALIZED', ?, 'ELAPSED', 'UTC', ?)
                    """,
                    orgId,
                    clientId,
                    entry.getKey(),
                    entry.getValue());
        }
    }

    private static String validateEmail(String rawEmail) {
        if (rawEmail == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String trimmed = rawEmail.trim();
        if (trimmed.length() < 5 || trimmed.length() > 254) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        int at = trimmed.indexOf('@');
        if (at <= 0 || at != trimmed.lastIndexOf('@') || at == trimmed.length() - 1) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String local = trimmed.substring(0, at);
        String domain = trimmed.substring(at + 1);
        int dot = domain.indexOf('.');
        if (local.isBlank() || dot <= 0 || domain.endsWith(".") || hasWhitespace(trimmed)) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        return trimmed;
    }

    private static boolean hasWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static String validateRequiredText(String raw, int minLen, int maxLen) {
        if (raw == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String trimmed = raw.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        return trimmed;
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }
}
