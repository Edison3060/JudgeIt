package io.muzoo.ssc.rescore.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {

    private static final Pattern ISSUER_NAMESPACE = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$");

    public record EngagementSummary(
            UUID engagementId,
            UUID clientId,
            String name,
            Long sourceEngagementId,
            String issuerNamespace,
            long sourceLogCount,
            long findingCount) {}

    public record ClientSummary(
            UUID clientId,
            String name,
            List<EngagementSummary> engagements) {}

    public record WorkspaceView(
            UUID organizationId,
            String organizationName,
            List<ClientSummary> clients) {}

    private final JdbcTemplate jdbc;
    private final AuthAccountService authAccountService;

    public WorkspaceService(JdbcTemplate jdbc, AuthAccountService authAccountService) {
        this.jdbc = jdbc;
        this.authAccountService = authAccountService;
    }

    public WorkspaceView getWorkspace(AuthenticatedUser user) {
        Map<UUID, ClientBuilder> clientsById = new LinkedHashMap<>();
        jdbc.query(
                """
                SELECT client_id, name
                FROM clients
                WHERE organization_id = ?
                ORDER BY created_at ASC, name ASC
                """,
                rs -> {
                    UUID clientId = rs.getObject("client_id", UUID.class);
                    clientsById.put(clientId, new ClientBuilder(clientId, rs.getString("name")));
                },
                user.organizationId());

        jdbc.query(
                """
                SELECT e.engagement_id,
                       e.client_id,
                       e.name,
                       e.source_engagement_id,
                       e.issuer_namespace,
                       (SELECT count(*)
                        FROM source_logs sl
                        WHERE sl.organization_id = e.organization_id
                          AND sl.client_id = e.client_id
                          AND sl.engagement_id = e.engagement_id) AS source_log_count,
                       (SELECT count(*)
                        FROM findings f
                        WHERE f.organization_id = e.organization_id
                          AND f.client_id = e.client_id
                          AND f.engagement_id = e.engagement_id) AS finding_count
                FROM engagements e
                WHERE e.organization_id = ?
                ORDER BY e.created_at ASC, e.name ASC
                """,
                rs -> {
                    UUID clientId = rs.getObject("client_id", UUID.class);
                    ClientBuilder builder = clientsById.get(clientId);
                    if (builder != null) {
                        Object rawSourceId = rs.getObject("source_engagement_id");
                        Long sourceId = rawSourceId == null ? null : ((Number) rawSourceId).longValue();
                        builder.engagements.add(new EngagementSummary(
                                rs.getObject("engagement_id", UUID.class),
                                clientId,
                                rs.getString("name"),
                                sourceId,
                                rs.getString("issuer_namespace"),
                                rs.getLong("source_log_count"),
                                rs.getLong("finding_count")));
                    }
                },
                user.organizationId());

        List<ClientSummary> clients = clientsById.values().stream()
                .map(b -> new ClientSummary(b.clientId, b.name, List.copyOf(b.engagements)))
                .toList();
        return new WorkspaceView(user.organizationId(), user.organizationName(), clients);
    }

    @Transactional
    public ClientSummary createClient(AuthenticatedUser user, String rawName) {
        String name = validateRequiredText(rawName, 160);
        UUID clientId = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO clients (organization_id, client_id, name) VALUES (?, ?, ?)",
                user.organizationId(),
                clientId,
                name);
        authAccountService.seedDefaultSlaPolicies(user.organizationId(), clientId);
        return new ClientSummary(clientId, name, List.of());
    }

    @Transactional
    public EngagementSummary createEngagement(
            AuthenticatedUser user,
            UUID clientId,
            String rawName,
            Long sourceEngagementId,
            String rawIssuerNamespace) {
        if (clientId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String name = validateRequiredText(rawName, 200);
        if (sourceEngagementId != null && sourceEngagementId <= 0) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String issuerNamespace = (rawIssuerNamespace == null || rawIssuerNamespace.isBlank())
                ? "research"
                : rawIssuerNamespace.trim();
        if (!ISSUER_NAMESPACE.matcher(issuerNamespace).matches()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        Long clientOwned = jdbc.queryForObject(
                "SELECT count(*) FROM clients WHERE organization_id = ? AND client_id = ?",
                Long.class,
                user.organizationId(),
                clientId);
        if (clientOwned == null || clientOwned == 0) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }

        UUID engagementId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO engagements (
                    organization_id, client_id, engagement_id, name, source_engagement_id, issuer_namespace
                ) VALUES (?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                clientId,
                engagementId,
                name,
                sourceEngagementId,
                issuerNamespace);
        return new EngagementSummary(engagementId, clientId, name, sourceEngagementId, issuerNamespace, 0L, 0L);
    }

    private static String validateRequiredText(String raw, int maxLen) {
        if (raw == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxLen) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        return trimmed;
    }

    private static final class ClientBuilder {
        final UUID clientId;
        final String name;
        final List<EngagementSummary> engagements = new ArrayList<>();

        ClientBuilder(UUID clientId, String name) {
            this.clientId = clientId;
            this.name = name;
        }
    }
}
