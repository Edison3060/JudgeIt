package io.muzoo.ssc.judgeit.security;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private static final String BASE_SELECT = """
            SELECT u.user_id, u.email, u.display_name, u.password_hash, u.enabled,
                   o.organization_id, o.name AS organization_name, m.role
            FROM users u
            JOIN user_memberships m ON m.user_id = u.user_id AND m.active = TRUE
            JOIN organizations o ON o.organization_id = m.organization_id
            """;

    private final JdbcTemplate jdbc;

    public DatabaseUserDetailsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("USER_NOT_FOUND");
        }
        String sql = BASE_SELECT
                + "WHERE lower(u.email) = lower(?) AND u.enabled = TRUE "
                + "ORDER BY m.created_at ASC LIMIT 1";
        List<AuthenticatedUser> matches = jdbc.query(sql, DatabaseUserDetailsService::mapRow, username.trim());
        if (matches.isEmpty()) {
            throw new UsernameNotFoundException("USER_NOT_FOUND");
        }
        return matches.getFirst();
    }

    public Optional<AuthenticatedUser> findActiveByUserId(UUID userId) {
        if (userId == null) {
            return Optional.empty();
        }
        String sql = BASE_SELECT
                + "WHERE u.user_id = ? AND u.enabled = TRUE "
                + "ORDER BY m.created_at ASC LIMIT 1";
        List<AuthenticatedUser> matches = jdbc.query(sql, DatabaseUserDetailsService::mapRow, userId);
        return matches.isEmpty() ? Optional.empty() : Optional.of(matches.getFirst());
    }

    private static AuthenticatedUser mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new AuthenticatedUser(
                rs.getObject("user_id", UUID.class),
                rs.getString("email"),
                rs.getString("display_name"),
                rs.getString("password_hash"),
                rs.getBoolean("enabled"),
                rs.getObject("organization_id", UUID.class),
                rs.getString("organization_name"),
                rs.getString("role"));
    }
}
