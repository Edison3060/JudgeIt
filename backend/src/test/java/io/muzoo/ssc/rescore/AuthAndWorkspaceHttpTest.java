package io.muzoo.ssc.rescore;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthAndWorkspaceHttpTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    private HttpClient newClient(CookieManager cookies) {
        return HttpClient.newBuilder()
                .cookieHandler(cookies)
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postJson(HttpClient client, String path, String csrfToken, String jsonBody)
            throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
        if (csrfToken != null) {
            builder.header("X-CSRF-Token", csrfToken);
        }
        builder.POST(HttpRequest.BodyPublishers.ofString(jsonBody));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String sessionId(CookieManager cookies) {
        return cookies.getCookieStore().getCookies().stream()
                .filter(c -> "JSESSIONID".equals(c.getName()))
                .map(HttpCookie::getValue)
                .findFirst()
                .orElse(null);
    }

    @Test
    void fullAuthRegistrationWorkspaceAndTenantIsolationFlow() throws Exception {
        CookieManager cookiesA = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        CookieManager cookiesB = new CookieManager(null, CookiePolicy.ACCEPT_ALL);

        try (HttpClient clientA = newClient(cookiesA); HttpClient clientB = newClient(cookiesB)) {
            assertEquals(403, get(clientA, "/api/session").statusCode());
            assertEquals(403, get(clientA, "/api/v1/workspaces").statusCode());

            String emailA = "auditor-" + UUID.randomUUID() + "@example.invalid";
            String registerPayloadA = JSON.writeValueAsString(java.util.Map.of(
                    "email", emailA,
                    "displayName", "Lead Auditor",
                    "password", "CorrectHorse123!",
                    "organizationName", "Audit Org Alpha"));

            // Register without CSRF fails closed
            assertEquals(403, postJson(clientA, "/api/auth/register", null, registerPayloadA).statusCode());

            // Fetch 43-char Base64URL CSRF token
            HttpResponse<String> csrfRes = get(clientA, "/api/auth/csrf");
            assertEquals(200, csrfRes.statusCode());
            JsonNode csrfJson = JSON.readTree(csrfRes.body());
            assertEquals("X-CSRF-Token", csrfJson.path("headerName").asText());
            String initialCsrf = csrfJson.path("token").asText();
            assertTrue(initialCsrf.matches("^[A-Za-z0-9_-]{43}$"), "Invalid CSRF format: " + initialCsrf);
            String preLoginSession = sessionId(cookiesA);

            // Registration succeeds (202), repeat is idempotent (202 without duplicate row)
            HttpResponse<String> reg1 = postJson(clientA, "/api/auth/register", initialCsrf, registerPayloadA);
            assertEquals(202, reg1.statusCode());
            HttpResponse<String> reg2 = postJson(clientA, "/api/auth/register", initialCsrf, registerPayloadA);
            assertEquals(202, reg2.statusCode());
            Long matchingUsers = jdbc.queryForObject(
                    "SELECT count(*) FROM users WHERE lower(email) = lower(?)",
                    Long.class,
                    emailA);
            assertEquals(1L, matchingUsers);

            // Wrong password rejected with 401
            String badLogin = JSON.writeValueAsString(java.util.Map.of("email", emailA, "password", "WrongPass999!"));
            assertEquals(401, postJson(clientA, "/api/auth/login", initialCsrf, badLogin).statusCode());

            // Valid login returns 200, rotated session & fresh 43-char CSRF token
            String goodLogin = JSON.writeValueAsString(java.util.Map.of("email", emailA, "password", "CorrectHorse123!"));
            HttpResponse<String> loginRes = postJson(clientA, "/api/auth/login", initialCsrf, goodLogin);
            assertEquals(200, loginRes.statusCode());
            JsonNode loginJson = JSON.readTree(loginRes.body());
            assertTrue(loginJson.path("authenticated").asBoolean());
            assertEquals("Lead Auditor", loginJson.path("displayName").asText());
            assertEquals("ADMIN", loginJson.path("role").asText());
            String sessionCsrf = loginJson.path("csrfToken").asText();
            assertTrue(sessionCsrf.matches("^[A-Za-z0-9_-]{43}$"));
            assertNotEquals(initialCsrf, sessionCsrf);
            String postLoginSession = sessionId(cookiesA);
            if (preLoginSession != null) {
                assertNotEquals(preLoginSession, postLoginSession);
            }

            // GET /api/session matches frontend/src/lib/auth.ts expectations
            HttpResponse<String> sessionRes = get(clientA, "/api/session");
            assertEquals(200, sessionRes.statusCode());
            JsonNode sessionJson = JSON.readTree(sessionRes.body());
            assertTrue(sessionJson.path("authenticated").asBoolean());
            assertEquals("Lead Auditor", sessionJson.path("displayName").asText());
            assertEquals(sessionCsrf, sessionJson.path("csrfToken").asText());
            UUID orgA = UUID.fromString(sessionJson.path("organizationId").asText());

            // Workspace bootstrapped with Default Client, Initial Engagement, and 4 default v1 SLA rows
            HttpResponse<String> wsRes = get(clientA, "/api/v1/workspaces");
            assertEquals(200, wsRes.statusCode());
            JsonNode wsJson = JSON.readTree(wsRes.body());
            assertEquals(orgA.toString(), wsJson.path("organizationId").asText());
            assertEquals(1, wsJson.path("clients").size());
            JsonNode defaultClient = wsJson.path("clients").get(0);
            assertEquals("Default Client", defaultClient.path("name").asText());
            UUID defaultClientId = UUID.fromString(defaultClient.path("clientId").asText());
            assertEquals(1, defaultClient.path("engagements").size());
            assertEquals("Initial Engagement", defaultClient.path("engagements").get(0).path("name").asText());

            Long slaRows = jdbc.queryForObject(
                    "SELECT count(*) FROM sla_policy_versions WHERE organization_id = ? AND client_id = ? AND version = 1",
                    Long.class,
                    orgA,
                    defaultClientId);
            assertEquals(4L, slaRows);

            // Create new client & engagement in orgA
            HttpResponse<String> newClientRes = postJson(clientA, "/api/v1/workspaces/clients", sessionCsrf,
                    "{\"name\":\"Acme Client\"}");
            assertEquals(201, newClientRes.statusCode());
            UUID newClientId = UUID.fromString(JSON.readTree(newClientRes.body()).path("clientId").asText());

            HttpResponse<String> newEngRes = postJson(clientA, "/api/v1/workspaces/engagements", sessionCsrf,
                    JSON.writeValueAsString(java.util.Map.of(
                            "clientId", newClientId.toString(),
                            "name", "Q4 Pentest Review",
                            "sourceEngagementId", 42,
                            "issuerNamespace", "research")));
            assertEquals(201, newEngRes.statusCode());
            assertEquals("Q4 Pentest Review", JSON.readTree(newEngRes.body()).path("name").asText());

            // Second user in separate session cannot see or modify orgA
            String csrfB = JSON.readTree(get(clientB, "/api/auth/csrf").body()).path("token").asText();
            String emailB = "other-" + UUID.randomUUID() + "@example.invalid";
            assertEquals(202, postJson(clientB, "/api/auth/register", csrfB, JSON.writeValueAsString(java.util.Map.of(
                    "email", emailB,
                    "displayName", "Second Auditor",
                    "password", "AnotherSecret123!",
                    "organizationName", "Audit Org Beta"))).statusCode());
            HttpResponse<String> loginB = postJson(clientB, "/api/auth/login", csrfB, JSON.writeValueAsString(java.util.Map.of(
                    "email", emailB,
                    "password", "AnotherSecret123!")));
            assertEquals(200, loginB.statusCode());
            String sessionCsrfB = JSON.readTree(loginB.body()).path("csrfToken").asText();

            HttpResponse<String> wsB = get(clientB, "/api/v1/workspaces");
            assertEquals(200, wsB.statusCode());
            assertNotEquals(orgA.toString(), JSON.readTree(wsB.body()).path("organizationId").asText());
            assertEquals(1, JSON.readTree(wsB.body()).path("clients").size());

            // Cross-tenant engagement creation under orgA's clientId denied with 404
            assertEquals(404, postJson(clientB, "/api/v1/workspaces/engagements", sessionCsrfB,
                    JSON.writeValueAsString(java.util.Map.of(
                            "clientId", newClientId.toString(),
                            "name", "Unauthorized Cross-Tenant Engagement"))).statusCode());

            // Logout requires valid CSRF and revokes session
            assertEquals(403, postJson(clientA, "/api/session/logout", initialCsrf, "{}").statusCode());
            assertEquals(204, postJson(clientA, "/api/session/logout", sessionCsrf, "{}").statusCode());
            assertEquals(403, get(clientA, "/api/session").statusCode());
        }
    }
}
