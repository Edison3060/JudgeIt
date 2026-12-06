package io.muzoo.ssc.rescore;

import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductionFindingsReportsExportHttpTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @LocalServerPort
    int port;

    private HttpClient newClient() {
        return HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    private HttpResponse<String> getText(HttpClient client, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<byte[]> getBytes(HttpClient client, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofByteArray());
    }

    private HttpResponse<String> sendJson(
            HttpClient client, String method, String path, String csrf, String jsonBody) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
        if (csrf != null) {
            builder.header("X-CSRF-Token", csrf);
        }
        builder.method(method, HttpRequest.BodyPublishers.ofString(jsonBody));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private record Actor(String csrf, UUID organizationId, UUID engagementId) {}

    private Actor registerAndLogin(HttpClient client, String orgName) throws Exception {
        String csrf0 = JSON.readTree(getText(client, "/api/auth/csrf").body()).path("token").asText();
        String email = "workflow-auditor-" + UUID.randomUUID() + "@example.invalid";
        assertEquals(202, sendJson(client, "POST", "/api/auth/register", csrf0, JSON.writeValueAsString(Map.of(
                "email", email,
                "displayName", "Senior Auditor",
                "password", "StrongAuditPass123!",
                "organizationName", orgName))).statusCode());
        HttpResponse<String> login = sendJson(client, "POST", "/api/auth/login", csrf0, JSON.writeValueAsString(Map.of(
                "email", email,
                "password", "StrongAuditPass123!")));
        assertEquals(200, login.statusCode());
        JsonNode loginJson = JSON.readTree(login.body());
        String csrf = loginJson.path("csrfToken").asText();
        UUID orgId = UUID.fromString(loginJson.path("organizationId").asText());
        JsonNode ws = JSON.readTree(getText(client, "/api/v1/workspaces").body());
        UUID engagementId = UUID.fromString(
                ws.path("clients").get(0).path("engagements").get(0).path("engagementId").asText());
        return new Actor(csrf, orgId, engagementId);
    }

    @Test
    void fullFindingCvssReferencesSlaPdfReportAndResolveExportWorkflow() throws Exception {
        try (HttpClient userA = newClient(); HttpClient userB = newClient()) {
            Actor a = registerAndLogin(userA, "Audit Org Primary");
            Actor b = registerAndLogin(userB, "Audit Org Secondary");

            // 1. Import Research evidence log
            UUID sourceLogId = UUID.randomUUID();
            String researchPayload = """
                    {
                      "engagementId": 55,
                      "engagementName": "api.example.com Pentest",
                      "exportedAt": "2026-12-05T10:00:00Z",
                      "totalLogCount": 1,
                      "inScopeTargets": [],
                      "logs": [{
                        "id": "%s",
                        "createdAt": "2026-12-05T09:00:00Z",
                        "authorName": "Lead",
                        "activityType": "WEB_APPLICATION_TESTING",
                        "title": "SQL Injection on search endpoint",
                        "description": "Unsanitized q param",
                        "result": "Database error returned",
                        "target": "api.example.com",
                        "outcome": "CONFIRMED",
                        "reviewState": "APPROVED",
                        "tags": [],
                        "attachmentFilenames": []
                      }]
                    }
                    """.formatted(sourceLogId);
            HttpResponse<String> importRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/imports",
                    a.csrf(),
                    researchPayload);
            assertEquals(201, importRes.statusCode());

            // 2. Create DRAFT finding linked to imported sourceLogId
            String createBody = JSON.writeValueAsString(Map.of(
                    "title", "SQL Injection in Search API",
                    "assetRef", "api.example.com",
                    "description", "The query parameter is concatenated directly into SQL.",
                    "impact", "Full read access to application tables.",
                    "remediation", "Replace dynamic SQL concatenation with parameterized queries.",
                    "sourceLogIds", List.of(sourceLogId.toString())));
            HttpResponse<String> createRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings",
                    a.csrf(),
                    createBody);
            assertEquals(201, createRes.statusCode());
            JsonNode createdFinding = JSON.readTree(createRes.body());
            UUID findingId = UUID.fromString(createdFinding.path("findingId").asText());
            assertEquals("DRAFT", createdFinding.path("status").asText());
            assertEquals(1L, createdFinding.path("revision").asLong());

            // Verify evidence log automatically transitioned to LINKED
            HttpResponse<String> evidenceDetail = getText(
                    userA,
                    "/api/v1/engagements/" + a.engagementId() + "/evidence/" + sourceLogId);
            assertEquals(200, evidenceDetail.statusCode());
            assertEquals("LINKED", JSON.readTree(evidenceDetail.body()).path("disposition").asText());

            // 3. Cannot finalize unscored finding -> 422 after IN_REVIEW
            String updateBody = JSON.writeValueAsString(Map.of(
                    "title", "SQL Injection in Search API (Confirmed)",
                    "assetRef", "api.example.com:443",
                    "description", "User input in /search?q= flows unescaped into PostgreSQL.",
                    "impact", "Confidentiality compromise of backend customer records.",
                    "remediation", "Use PreparedStatement bind parameters.\nValidate input types."));
            HttpResponse<String> updatedRes = sendJson(
                    userA,
                    "PUT",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId,
                    a.csrf(),
                    updateBody);
            assertEquals(200, updatedRes.statusCode());
            assertEquals(2L, JSON.readTree(updatedRes.body()).path("revision").asLong());

            // Direct DRAFT -> FINALIZED rejected with 409
            assertEquals(409, sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/transition",
                    a.csrf(),
                    "{\"targetStatus\":\"FINALIZED\"}").statusCode());

            // 4. Score with CVSS v4.0 (critical base vector from CvssCalculatorTest)
            String vector = "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:H/SI:H/SA:H";
            HttpResponse<String> cvssRes = sendJson(
                    userA,
                    "PUT",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/cvss",
                    a.csrf(),
                    JSON.writeValueAsString(Map.of("vector", vector)));
            assertEquals(200, cvssRes.statusCode());
            JsonNode scored = JSON.readTree(cvssRes.body());
            assertEquals("4.0", scored.path("cvss").path("standardVersion").asText());
            assertEquals("CRITICAL", scored.path("cvss").path("severity").asText());
            assertEquals(new BigDecimal("10.0"), scored.path("cvss").path("score").decimalValue());
            assertEquals("CRITICAL", scored.path("priority").asText());

            // 5. Add canonical CWE & OWASP references
            assertEquals(201, sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/references",
                    a.csrf(),
                    "{\"type\":\"CWE\",\"identifier\":\"CWE-89\"}").statusCode());
            HttpResponse<String> refRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/references",
                    a.csrf(),
                    "{\"type\":\"OWASP\",\"identifier\":\"A03:2021\"}");
            assertEquals(201, refRes.statusCode());
            assertEquals(2, JSON.readTree(refRes.body()).path("references").size());

            // 6. Override priority CRITICAL -> HIGH with rationale
            HttpResponse<String> prioRes = sendJson(
                    userA,
                    "PUT",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/priority",
                    a.csrf(),
                    "{\"priority\":\"HIGH\",\"rationale\":\"Compensating WAF limits immediate exploitation.\"}");
            assertEquals(200, prioRes.statusCode());
            assertEquals("HIGH", JSON.readTree(prioRes.body()).path("priority").asText());
            assertEquals(1, JSON.readTree(prioRes.body()).path("priorityAudit").size());

            // 7. Transition DRAFT -> IN_REVIEW -> FINALIZED and confirm automatic SLA assignment (+30d for HIGH)
            assertEquals(200, sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/transition",
                    a.csrf(),
                    "{\"targetStatus\":\"IN_REVIEW\"}").statusCode());
            HttpResponse<String> finalizedRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/transition",
                    a.csrf(),
                    "{\"targetStatus\":\"FINALIZED\"}");
            assertEquals(200, finalizedRes.statusCode());
            JsonNode finalized = JSON.readTree(finalizedRes.body());
            assertEquals("FINALIZED", finalized.path("status").asText());
            Instant startedAt = Instant.parse(finalized.path("sla").path("startedAt").asText());
            Instant originalDueAt = Instant.parse(finalized.path("sla").path("originalDueAt").asText());
            assertEquals(30L, ChronoUnit.DAYS.between(startedAt, originalDueAt));

            // 8. Extend SLA by +15 days
            Instant extendedDueAt = originalDueAt.plus(15, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
            HttpResponse<String> extRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId + "/sla/extensions",
                    a.csrf(),
                    JSON.writeValueAsString(Map.of(
                            "dueAt", extendedDueAt.toString(),
                            "rationale", "Requires coordinated database deployment window.")));
            assertEquals(201, extRes.statusCode());
            assertEquals(
                    extendedDueAt.toString(),
                    JSON.readTree(extRes.body()).path("sla").path("effectiveDueAt").asText());

            // 9. List SLA policies
            HttpResponse<String> slaPolicies = getText(
                    userA,
                    "/api/v1/engagements/" + a.engagementId() + "/sla-policies");
            assertEquals(200, slaPolicies.statusCode());
            assertEquals(4, JSON.readTree(slaPolicies.body()).size());

            // 10. Generate PDF report, approve it, download and inspect text via PDFBox
            HttpResponse<String> genReportRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/reports",
                    a.csrf(),
                    "{\"title\":\"Q4 Executive Security Report\"}");
            assertEquals(201, genReportRes.statusCode());
            JsonNode draftReport = JSON.readTree(genReportRes.body());
            UUID reportId = UUID.fromString(draftReport.path("reportId").asText());
            assertEquals("DRAFT", draftReport.path("status").asText());
            assertEquals(1, draftReport.path("findingCount").asInt());

            HttpResponse<String> approveRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/reports/" + reportId + "/approve",
                    a.csrf(),
                    "{}");
            assertEquals(200, approveRes.statusCode());
            assertEquals("APPROVED", JSON.readTree(approveRes.body()).path("status").asText());

            HttpResponse<byte[]> pdfRes = getBytes(
                    userA,
                    "/api/v1/engagements/" + a.engagementId() + "/reports/" + reportId + "/pdf");
            assertEquals(200, pdfRes.statusCode());
            assertEquals("application/pdf", pdfRes.headers().firstValue("Content-Type").orElse(""));
            try (PDDocument pdfDoc = Loader.loadPDF(pdfRes.body())) {
                String extracted = new PDFTextStripper().getText(pdfDoc);
                assertTrue(extracted.contains("Q4 Executive Security Report"));
                assertTrue(extracted.contains("SQL Injection in Search API (Confirmed)"));
                assertTrue(extracted.contains("CVSS:4.0/"));
                assertTrue(extracted.contains("CWE-89"));
            }

            // 11. Generate & download Resolve rescore-remediation/1 export
            HttpResponse<String> createExportRes = sendJson(
                    userA,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/exports/remediation",
                    a.csrf(),
                    "{}");
            assertEquals(201, createExportRes.statusCode());
            JsonNode exportSummary = JSON.readTree(createExportRes.body());
            UUID exportId = UUID.fromString(exportSummary.path("exportId").asText());
            assertEquals("rescore-remediation/1", exportSummary.path("schemaVersion").asText());
            assertEquals(1, exportSummary.path("taskCount").asInt());

            HttpResponse<byte[]> downloadExportRes = getBytes(
                    userA,
                    "/api/v1/engagements/" + a.engagementId() + "/exports/" + exportId + "/download");
            assertEquals(200, downloadExportRes.statusCode());
            JsonNode exportDoc = JSON.readTree(downloadExportRes.body());
            assertEquals("rescore-remediation/1", exportDoc.path("schemaVersion").asText());
            assertEquals("Rescore", exportDoc.path("sourceApp").asText());
            assertEquals(a.organizationId().toString(), exportDoc.path("tenantId").asText());
            assertEquals(1, exportDoc.path("tasks").size());
            JsonNode task = exportDoc.path("tasks").get(0);
            assertEquals(findingId.toString(), task.path("sourceFindingId").asText());
            assertEquals(sourceLogId.toString(), task.path("sourceLogIds").get(0).asText());
            assertEquals("api.example.com:443", task.path("assetRef").asText());
            assertEquals("4.0", task.path("cvssVersion").asText());
            assertEquals(new BigDecimal("10.0"), task.path("cvssScore").decimalValue());
            assertEquals("HIGH", task.path("priority").asText());
            assertEquals(extendedDueAt.toString(), task.path("dueAt").asText());
            assertEquals("v1", task.path("policyVersion").asText());
            assertTrue(task.path("dueAt").asText().matches("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$"));

            // 12. Cross-tenant isolation: User B receives 404 across all finding, report, and export endpoints
            assertEquals(404, getText(userB, "/api/v1/engagements/" + a.engagementId() + "/findings").statusCode());
            assertEquals(404, getText(userB, "/api/v1/engagements/" + a.engagementId() + "/findings/" + findingId).statusCode());
            assertEquals(404, getText(userB, "/api/v1/engagements/" + a.engagementId() + "/reports/" + reportId + "/pdf").statusCode());
            assertEquals(404, getText(userB, "/api/v1/engagements/" + a.engagementId() + "/exports/" + exportId + "/download").statusCode());
            assertEquals(404, sendJson(
                    userB,
                    "POST",
                    "/api/v1/engagements/" + a.engagementId() + "/exports/remediation",
                    b.csrf(),
                    "{}").statusCode());
        }
    }
}
