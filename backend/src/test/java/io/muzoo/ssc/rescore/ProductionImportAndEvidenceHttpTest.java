package io.muzoo.ssc.rescore;

import java.io.ByteArrayOutputStream;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductionImportAndEvidenceHttpTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    private HttpClient newClient() {
        return HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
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

    private HttpResponse<String> requestJson(
            HttpClient client, String method, String path, String csrf, String jsonBody, String xFilename)
            throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
        if (csrf != null) {
            builder.header("X-CSRF-Token", csrf);
        }
        if (xFilename != null) {
            builder.header("X-Filename", xFilename);
        }
        builder.method(method, HttpRequest.BodyPublishers.ofString(jsonBody));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postMultipart(
            HttpClient client, String path, String csrf, String filename, byte[] content) throws Exception {
        String boundary = "----RescoreBoundary" + UUID.randomUUID().toString().replace("-", "");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n"
                + "Content-Type: application/json\r\n\r\n";
        baos.write(header.getBytes(StandardCharsets.UTF_8));
        baos.write(content);
        baos.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Accept", "application/json")
                .header("X-CSRF-Token", csrf)
                .POST(HttpRequest.BodyPublishers.ofByteArray(baos.toByteArray()))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private SessionContext registerAndLogin(HttpClient client, String orgName) throws Exception {
        String csrf0 = JSON.readTree(get(client, "/api/auth/csrf").body()).path("token").asText();
        String email = "import-auditor-" + UUID.randomUUID() + "@example.invalid";
        assertEquals(202, requestJson(client, "POST", "/api/auth/register", csrf0, JSON.writeValueAsString(Map.of(
                "email", email,
                "displayName", "Import Auditor",
                "password", "StrongPass123!",
                "organizationName", orgName)), null).statusCode());
        HttpResponse<String> login = requestJson(client, "POST", "/api/auth/login", csrf0, JSON.writeValueAsString(Map.of(
                "email", email,
                "password", "StrongPass123!")), null);
        assertEquals(200, login.statusCode());
        String csrf = JSON.readTree(login.body()).path("csrfToken").asText();
        JsonNode ws = JSON.readTree(get(client, "/api/v1/workspaces").body());
        UUID clientId = UUID.fromString(ws.path("clients").get(0).path("clientId").asText());
        UUID engagementId = UUID.fromString(
                ws.path("clients").get(0).path("engagements").get(0).path("engagementId").asText());
        return new SessionContext(csrf, clientId, engagementId);
    }

    private record SessionContext(String csrf, UUID clientId, UUID engagementId) {}

    private static String samplePayload(
            long engagementId,
            String targetsJson,
            String tagsJson,
            String logsJson) {
        return """
                {
                  "engagementId": %d,
                  "engagementName": "app.example.com Assessment",
                  "description": "Production handoff check",
                  "startDate": "2026-12-01",
                  "dueDate": null,
                  "leaderName": "Lead",
                  "members": [{"email":"lead@example.invalid","displayName":"Lead","role":"LEADER"}],
                  "inScopeTargets": %s,
                  "allowedHours": null,
                  "allowedTechniques": null,
                  "forbiddenTechniques": null,
                  "emergencyContacts": null,
                  "outOfScope": null,
                  "exportedAt": "2026-12-05T10:00:00Z",
                  "totalLogCount": 2,
                  "logs": [%s]
                }
                """.formatted(engagementId, targetsJson, logsJson);
    }

    private static String logEntry(UUID id, String reviewState, String title, String tagsJson) {
        return """
                {
                  "id": "%s",
                  "createdAt": "2026-12-05T09:00:00Z",
                  "authorName": "Lead",
                  "activityType": "RECONNAISSANCE",
                  "title": "%s",
                  "description": "**Observed** behavior",
                  "result": "Evidence body",
                  "target": "app.example.com",
                  "toolUsed": "curl",
                  "outcome": "CONFIRMED",
                  "reviewState": "%s",
                  "tags": %s,
                  "codeBlock": "GET /admin",
                  "codeLanguage": "http",
                  "attachmentFilenames": ["proof.png"]
                }
                """.formatted(id, title, reviewState, tagsJson);
    }

    @Test
    void researchJsonImportReplayReexportNullableAndCrossTenantIsolationWorkEndToEnd() throws Exception {
        try (HttpClient userA = newClient(); HttpClient userB = newClient()) {
            SessionContext ctxA = registerAndLogin(userA, "Org A");
            SessionContext ctxB = registerAndLogin(userB, "Org B");

            UUID log1 = UUID.randomUUID();
            UUID log2 = UUID.randomUUID();

            // 1. Raw application/json with dotted filename and empty arrays [] -> 201 Created + binds sourceEngagementId=42
            String exportV1 = samplePayload(42L, "[]", "[]", logEntry(log1, "APPROVED", "Open admin endpoint", "[]"));
            HttpResponse<String> res1 = requestJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxA.csrf(),
                    exportV1,
                    "app.example.com-evidence.json");
            assertEquals(201, res1.statusCode());
            JsonNode receipt1 = JSON.readTree(res1.body());
            assertEquals(1, receipt1.path("newSourceLogs").asInt());
            assertEquals(0, receipt1.path("reusedSourceLogs").asInt());
            assertFalse(receipt1.path("repeatedFile").asBoolean());
            assertEquals("app.example.com-evidence.json", receipt1.path("sourceFilename").asText());
            assertEquals(42L, receipt1.path("sourceEngagementId").asLong());

            // 2. Exact replay -> 200 OK, repeatedFile=true, 0 new logs
            HttpResponse<String> replay = requestJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxA.csrf(),
                    exportV1,
                    "app.example.com-evidence.json");
            assertEquals(200, replay.statusCode());
            JsonNode replayJson = JSON.readTree(replay.body());
            assertTrue(replayJson.path("repeatedFile").asBoolean());
            assertEquals(0, replayJson.path("newSourceLogs").asInt());
            assertEquals(1, replayJson.path("reusedSourceLogs").asInt());

            // 3. Research re-export with log1 flipped APPROVED->EXPORTED + new log2 -> 201 Created, no false conflict
            String exportV2 = samplePayload(
                    42L,
                    "[\"app.example.com\"]",
                    "[\"auth\"]",
                    logEntry(log1, "EXPORTED", "Open admin endpoint", "[]")
                            + "," + logEntry(log2, "APPROVED", "Second approved finding log", "[\"auth\"]"));
            HttpResponse<String> res2 = requestJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxA.csrf(),
                    exportV2,
                    "app.example.com-evidence.json");
            assertEquals(201, res2.statusCode());
            JsonNode receipt2 = JSON.readTree(res2.body());
            assertEquals(1, receipt2.path("newSourceLogs").asInt());
            assertEquals(1, receipt2.path("reusedSourceLogs").asInt());
            assertFalse(receipt2.path("repeatedFile").asBoolean());

            // 4. Tampered log1 content -> 409 Conflict and rollback (log count remains 2)
            String tampered = samplePayload(
                    42L,
                    "[]",
                    "[]",
                    logEntry(log1, "EXPORTED", "Tampered Title", "[]")
                            + "," + logEntry(UUID.randomUUID(), "APPROVED", "Should Rollback", "[]"));
            assertEquals(409, requestJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxA.csrf(),
                    tampered,
                    "tampered.json").statusCode());

            // 5. Wrong source engagementId into already bound engagement -> 409 Conflict
            String wrongEng = samplePayload(999L, "[]", "[]", logEntry(UUID.randomUUID(), "APPROVED", "Wrong eng", "[]"));
            assertEquals(409, requestJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxA.csrf(),
                    wrongEng,
                    "wrong-eng.json").statusCode());

            // 6. Second engagement in Org A accepts multipart/form-data with _leading-underscore filename and historical null collections
            HttpResponse<String> createEng2 = requestJson(
                    userA,
                    "POST",
                    "/api/v1/workspaces/engagements",
                    ctxA.csrf(),
                    JSON.writeValueAsString(Map.of(
                            "clientId", ctxA.clientId().toString(),
                            "name", "Legacy Multipart Engagement")),
                    null);
            assertEquals(201, createEng2.statusCode());
            UUID eng2 = UUID.fromString(JSON.readTree(createEng2.body()).path("engagementId").asText());
            UUID log3 = UUID.randomUUID();
            String historicalNullPayload = samplePayload(77L, "null", "null", logEntry(log3, "APPROVED", "Historical null arrays", "null"));
            HttpResponse<String> res3 = postMultipart(
                    userA,
                    "/api/v1/engagements/" + eng2 + "/imports",
                    ctxA.csrf(),
                    "_legacy-evidence.json",
                    historicalNullPayload.getBytes(StandardCharsets.UTF_8));
            assertEquals(201, res3.statusCode());
            assertEquals(1, JSON.readTree(res3.body()).path("newSourceLogs").asInt());

            // 7. List imports & evidence + filter + detail + disposition updates
            HttpResponse<String> importsList = get(userA, "/api/v1/engagements/" + ctxA.engagementId() + "/imports");
            assertEquals(200, importsList.statusCode());
            assertEquals(2, JSON.readTree(importsList.body()).size());

            HttpResponse<String> pendingList = get(
                    userA,
                    "/api/v1/engagements/" + ctxA.engagementId() + "/evidence?disposition=PENDING");
            assertEquals(200, pendingList.statusCode());
            assertEquals(2, JSON.readTree(pendingList.body()).size());

            HttpResponse<String> upd1 = requestJson(
                    userA,
                    "PUT",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/evidence/" + log1 + "/disposition",
                    ctxA.csrf(),
                    "{\"disposition\":\"REVIEWED\"}",
                    null);
            assertEquals(200, upd1.statusCode());
            assertEquals("REVIEWED", JSON.readTree(upd1.body()).path("disposition").asText());
            assertEquals(2, JSON.readTree(upd1.body()).path("revision").asInt());

            HttpResponse<String> upd2 = requestJson(
                    userA,
                    "PUT",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/evidence/" + log1 + "/disposition",
                    ctxA.csrf(),
                    "{\"disposition\":\"NOT_ACTIONABLE\"}",
                    null);
            assertEquals(200, upd2.statusCode());
            assertEquals(3, JSON.readTree(upd2.body()).path("revision").asInt());

            HttpResponse<String> detailRes = get(
                    userA,
                    "/api/v1/engagements/" + ctxA.engagementId() + "/evidence/" + log1);
            assertEquals(200, detailRes.statusCode());
            JsonNode detail = JSON.readTree(detailRes.body());
            assertEquals("Open admin endpoint", detail.path("title").asText());
            assertEquals("NOT_ACTIONABLE", detail.path("disposition").asText());
            assertEquals(3, detail.path("dispositionHistory").size());
            assertEquals("app.example.com-evidence.json", detail.path("provenance").path("sourceFilename").asText());

            // 8. Cross-tenant isolation: User B gets 404 across all import and evidence endpoints
            assertEquals(404, get(userB, "/api/v1/engagements/" + ctxA.engagementId() + "/imports").statusCode());
            assertEquals(404, get(userB, "/api/v1/engagements/" + ctxA.engagementId() + "/evidence").statusCode());
            assertEquals(404, get(userB, "/api/v1/engagements/" + ctxA.engagementId() + "/evidence/" + log1).statusCode());
            assertEquals(404, requestJson(
                    userB,
                    "PUT",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/evidence/" + log1 + "/disposition",
                    ctxB.csrf(),
                    "{\"disposition\":\"REVIEWED\"}",
                    null).statusCode());
            assertEquals(404, requestJson(
                    userB,
                    "POST",
                    "/api/v1/engagements/" + ctxA.engagementId() + "/imports",
                    ctxB.csrf(),
                    exportV1,
                    "cross-tenant.json").statusCode());

            // Verify only expected 2 source logs exist in Org A's first engagement
            Long logCount = jdbc.queryForObject(
                    "SELECT count(*) FROM source_logs WHERE engagement_id = ?",
                    Long.class,
                    ctxA.engagementId());
            assertEquals(2L, logCount);
        }
    }
}
