package io.muzoo.ssc.rescore.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.FindingPriority;
import io.muzoo.ssc.rescore.report.ProductionReportPdfGenerator;
import io.muzoo.ssc.rescore.report.ProductionReportPdfGenerator.ReportSections;
import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.CvssView;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.EngagementRow;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.FindingDetail;
import io.muzoo.ssc.rescore.web.dto.RemediationTaskExport;
import io.muzoo.ssc.rescore.web.dto.RemediationTaskExport.Deadline;
import io.muzoo.ssc.rescore.web.dto.RemediationTaskExport.Metadata;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProductionReportAndExportService {

    private static final int MAX_EXPORT_BYTES = 1_000_000;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    public record ReportSummary(
            UUID reportId,
            UUID engagementId,
            String title,
            String status,
            int findingCount,
            String contentSha256,
            UUID createdBy,
            UUID approvedBy,
            Instant createdAt,
            Instant approvedAt) {}

    public record GenerateReportInput(
            String title,
            String executiveSummary,
            String scope,
            String methodology,
            String limitations) {}

    public record PdfDownload(String filename, byte[] bytes) {}

    public record CreateExportInput(
            String producerNamespace,
            UUID recipientTenantId) {}

    public record RemediationExportSummary(
            UUID exportId,
            UUID engagementId,
            String schemaVersion,
            int taskCount,
            String payloadSha256,
            UUID exportedBy,
            Instant exportedAt) {}

    public record JsonDownload(String filename, byte[] bytes) {}

    private record ExportBatch(
            String schemaVersion,
            String sourceApp,
            String producerNamespace,
            UUID tenantId,
            UUID exportId,
            String generatedAt,
            List<RemediationTaskExport> tasks) {}

    private final JdbcTemplate jdbc;
    private final ProductionFindingsService findingsService;
    private final ProductionReportPdfGenerator pdfGenerator;
    private final Clock clock;

    @Autowired
    public ProductionReportAndExportService(
            JdbcTemplate jdbc,
            ProductionFindingsService findingsService,
            ProductionReportPdfGenerator pdfGenerator) {
        this(jdbc, findingsService, pdfGenerator, Clock.systemUTC());
    }

    ProductionReportAndExportService(
            JdbcTemplate jdbc,
            ProductionFindingsService findingsService,
            ProductionReportPdfGenerator pdfGenerator,
            Clock clock) {
        this.jdbc = jdbc;
        this.findingsService = findingsService;
        this.pdfGenerator = pdfGenerator;
        this.clock = clock;
    }

    public List<ReportSummary> listReports(AuthenticatedUser user, UUID engagementId) {
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        return jdbc.query(
                """
                SELECT report_id, engagement_id, title, status, finding_count, content_sha256,
                       created_by, approved_by, created_at, approved_at
                FROM reports
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                ORDER BY created_at DESC, report_id DESC
                """,
                (rs, rowNum) -> {
                    Timestamp approvedTs = rs.getTimestamp("approved_at");
                    return new ReportSummary(
                            rs.getObject("report_id", UUID.class),
                            rs.getObject("engagement_id", UUID.class),
                            rs.getString("title"),
                            rs.getString("status"),
                            rs.getInt("finding_count"),
                            rs.getString("content_sha256"),
                            rs.getObject("created_by", UUID.class),
                            rs.getObject("approved_by", UUID.class),
                            rs.getTimestamp("created_at").toInstant(),
                            approvedTs == null ? null : approvedTs.toInstant());
                },
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace());
    }

    @Transactional
    public ReportSummary generateReport(
            AuthenticatedUser user,
            UUID engagementId,
            GenerateReportInput input) {
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        String title = (input == null || input.title() == null || input.title().isBlank())
                ? eng.name() + " Audit Report"
                : validateText(input.title(), 200);
        String execSummary = textOrDefault(
                input == null ? null : input.executiveSummary(),
                "This report summarizes finalized security findings validated during the engagement.",
                2000);
        String scope = textOrDefault(
                input == null ? null : input.scope(),
                "Authorized assessment scope imported from Research engagement logs.",
                1000);
        String methodology = textOrDefault(
                input == null ? null : input.methodology(),
                "Evidence-backed manual security validation and CVSS v4.0 scoring.",
                2000);
        String limitations = textOrDefault(
                input == null ? null : input.limitations(),
                "Point-in-time evaluation constrained to reviewed source evidence.",
                1000);

        List<FindingDetail> finalized = findingsService.listFinalizedFindings(user, eng);
        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        byte[] pdfBytes;
        try {
            pdfBytes = pdfGenerator.render(new ReportSections(
                    title, eng.name(), execSummary, scope, methodology, limitations, now, finalized));
        } catch (IllegalStateException ex) {
            throw new ApiException(ApiErrorKind.UNPROCESSABLE_ENTITY);
        }
        String sha256 = sha256(pdfBytes);
        UUID reportId = UUID.randomUUID();
        Timestamp nowTs = Timestamp.from(now);

        jdbc.update(
                """
                INSERT INTO reports (
                    report_id, organization_id, client_id, engagement_id, issuer_namespace,
                    title, status, finding_count, content_sha256, pdf_bytes, created_by, created_at
                ) VALUES (?, ?, ?, ?, ?, ?, 'DRAFT', ?, ?, ?, ?, ?)
                """,
                reportId,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                title,
                finalized.size(),
                sha256,
                pdfBytes,
                user.userId(),
                nowTs);

        return new ReportSummary(
                reportId,
                engagementId,
                title,
                "DRAFT",
                finalized.size(),
                sha256,
                user.userId(),
                null,
                now,
                null);
    }

    @Transactional
    public ReportSummary approveReport(AuthenticatedUser user, UUID engagementId, UUID reportId) {
        if (reportId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        List<ReportSummary> rows = jdbc.query(
                """
                SELECT report_id, engagement_id, title, status, finding_count, content_sha256,
                       created_by, approved_by, created_at, approved_at
                FROM reports
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND report_id = ?
                """,
                (rs, rowNum) -> {
                    Timestamp approvedTs = rs.getTimestamp("approved_at");
                    return new ReportSummary(
                            rs.getObject("report_id", UUID.class),
                            rs.getObject("engagement_id", UUID.class),
                            rs.getString("title"),
                            rs.getString("status"),
                            rs.getInt("finding_count"),
                            rs.getString("content_sha256"),
                            rs.getObject("created_by", UUID.class),
                            rs.getObject("approved_by", UUID.class),
                            rs.getTimestamp("created_at").toInstant(),
                            approvedTs == null ? null : approvedTs.toInstant());
                },
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                reportId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        ReportSummary existing = rows.getFirst();
        if ("APPROVED".equals(existing.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        Instant approvedAt = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        jdbc.update(
                """
                UPDATE reports
                SET status = 'APPROVED',
                    approved_by = ?,
                    approved_at = ?
                WHERE report_id = ?
                  AND organization_id = ?
                """,
                user.userId(),
                Timestamp.from(approvedAt),
                reportId,
                user.organizationId());

        return new ReportSummary(
                existing.reportId(),
                existing.engagementId(),
                existing.title(),
                "APPROVED",
                existing.findingCount(),
                existing.contentSha256(),
                existing.createdBy(),
                user.userId(),
                existing.createdAt(),
                approvedAt);
    }

    public PdfDownload downloadReportPdf(AuthenticatedUser user, UUID engagementId, UUID reportId) {
        if (reportId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        List<PdfDownload> rows = jdbc.query(
                """
                SELECT title, pdf_bytes
                FROM reports
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND report_id = ?
                """,
                (rs, rowNum) -> new PdfDownload(
                        safeFilename(rs.getString("title"), ".pdf"),
                        rs.getBytes("pdf_bytes")),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                reportId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return rows.getFirst();
    }

    public List<RemediationExportSummary> listExports(AuthenticatedUser user, UUID engagementId) {
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        return jdbc.query(
                """
                SELECT export_id, engagement_id, schema_version, task_count, payload_sha256,
                       exported_by, exported_at
                FROM remediation_exports
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                ORDER BY exported_at DESC, export_id DESC
                """,
                (rs, rowNum) -> new RemediationExportSummary(
                        rs.getObject("export_id", UUID.class),
                        rs.getObject("engagement_id", UUID.class),
                        rs.getString("schema_version"),
                        rs.getInt("task_count"),
                        rs.getString("payload_sha256"),
                        rs.getObject("exported_by", UUID.class),
                        rs.getTimestamp("exported_at").toInstant()),
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace());
    }

    @Transactional
    public RemediationExportSummary createRemediationExport(
            AuthenticatedUser user,
            UUID engagementId,
            CreateExportInput input) {
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        List<FindingDetail> finalized = findingsService.listFinalizedFindings(user, eng).stream()
                .filter(f -> f.cvss() != null && f.sla() != null)
                .toList();
        if (finalized.isEmpty()) {
            throw new ApiException(ApiErrorKind.UNPROCESSABLE_ENTITY);
        }

        String producerNamespace = sanitizeNamespace(
                input == null || input.producerNamespace() == null || input.producerNamespace().isBlank()
                        ? eng.issuerNamespace()
                        : input.producerNamespace());
        UUID recipientTenantId = (input != null && input.recipientTenantId() != null)
                ? input.recipientTenantId()
                : user.organizationId();

        List<RemediationTaskExport> tasks = finalized.stream()
                .map(ProductionReportAndExportService::projectTask)
                .toList();

        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        UUID exportId = UUID.randomUUID();
        ExportBatch batch = new ExportBatch(
                "rescore-remediation/1",
                "Rescore",
                producerNamespace,
                recipientTenantId,
                exportId,
                RemediationTaskExport.utc(now),
                tasks);
        byte[] bytes = JSON.writeValueAsBytes(batch);
        if (bytes.length > MAX_EXPORT_BYTES) {
            throw new ApiException(ApiErrorKind.UNPROCESSABLE_ENTITY);
        }
        String jsonText = new String(bytes, StandardCharsets.UTF_8);
        String sha256 = sha256(bytes);

        jdbc.update(
                """
                INSERT INTO remediation_exports (
                    export_id, organization_id, client_id, engagement_id, issuer_namespace,
                    schema_version, task_count, payload_sha256, payload_json, exported_by, exported_at
                ) VALUES (?, ?, ?, ?, ?, 'rescore-remediation/1', ?, ?, CAST(? AS jsonb), ?, ?)
                """,
                exportId,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                tasks.size(),
                sha256,
                jsonText,
                user.userId(),
                Timestamp.from(now));

        return new RemediationExportSummary(
                exportId,
                engagementId,
                "rescore-remediation/1",
                tasks.size(),
                sha256,
                user.userId(),
                now);
    }

    public JsonDownload downloadRemediationExport(
            AuthenticatedUser user,
            UUID engagementId,
            UUID exportId) {
        if (exportId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = findingsService.requireOwnedEngagement(user.organizationId(), engagementId);
        List<String> payloads = jdbc.queryForList(
                """
                SELECT payload_json::text
                FROM remediation_exports
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND export_id = ?
                """,
                String.class,
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace(),
                exportId);
        if (payloads.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return new JsonDownload(
                "remediation-tasks-" + exportId + ".json",
                payloads.getFirst().getBytes(StandardCharsets.UTF_8));
    }

    private static RemediationTaskExport projectTask(FindingDetail detail) {
        CvssView cvss = detail.cvss();
        CvssAssessment assessment = new CvssAssessment(
                cvss.vector(),
                CvssAssessment.Nomenclature.valueOf(cvss.nomenclature()),
                cvss.baseScore(),
                cvss.score(),
                cvss.engine());
        FindingPriority.Level priority = FindingPriority.Level.valueOf(detail.priority());
        String rationale = sanitizeSingleLine(
                detail.priorityRationale() == null || detail.priorityRationale().isBlank()
                        ? "Derived from CVSS v4.0 severity"
                        : detail.priorityRationale(),
                500);
        String guidance = sanitizeSingleLine(detail.remediation(), 2000);
        Instant sourceEventAt = detail.sla().startedAt().truncatedTo(ChronoUnit.SECONDS);
        Instant dueAt = detail.sla().effectiveDueAt().truncatedTo(ChronoUnit.SECONDS);
        Deadline deadline = new Deadline(
                sourceEventAt,
                dueAt,
                "v" + detail.sla().policyVersion(),
                detail.sla().timezone());
        Metadata metadata = new Metadata(assessment, priority, rationale, guidance, deadline);
        return RemediationTaskExport.project(detail.findingId(), detail.sourceLogIds(), detail.assetRef(), metadata);
    }

    private static String sanitizeSingleLine(String raw, int maxLen) {
        if (raw == null || raw.isBlank()) {
            return "See finding remediation details.";
        }
        StringBuilder sb = new StringBuilder();
        boolean lastWasSpace = true;
        for (int i = 0; i < raw.length(); i++) {
            int cp = raw.codePointAt(i);
            if (Character.isSupplementaryCodePoint(cp)) {
                i++;
            }
            if (Character.isISOControl(cp) || Character.isWhitespace(cp)) {
                if (!lastWasSpace) {
                    sb.append(' ');
                    lastWasSpace = true;
                }
            } else if (Character.getType(cp) != Character.SURROGATE) {
                sb.appendCodePoint(cp);
                lastWasSpace = false;
            }
            if (sb.length() >= maxLen) {
                break;
            }
        }
        String result = sb.toString().trim();
        if (result.length() > maxLen) {
            result = result.substring(0, maxLen).trim();
        }
        return result.isEmpty() ? "See finding remediation details." : result;
    }

    private static String sanitizeNamespace(String raw) {
        if (raw == null) {
            return "rescore";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > 120) {
            return "rescore";
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == '-';
            if (!ok) {
                return "rescore";
            }
        }
        return trimmed;
    }

    private static String safeFilename(String title, String ext) {
        StringBuilder sb = new StringBuilder();
        if (title != null) {
            for (int i = 0; i < title.length() && sb.length() < 64; i++) {
                char c = title.charAt(i);
                if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                        || c == '.' || c == '_' || c == '-') {
                    sb.append(c);
                } else if (c == ' ') {
                    sb.append('-');
                }
            }
        }
        String base = sb.toString();
        if (base.isEmpty() || ".".equals(base) || "..".equals(base)) {
            base = "rescore-report";
        }
        return base + ext;
    }

    private static String validateText(String raw, int maxLen) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxLen) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        return trimmed;
    }

    private static String textOrDefault(String raw, String fallback, int maxLen) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return validateText(raw, maxLen);
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA256_UNAVAILABLE", unavailable);
        }
    }
}
