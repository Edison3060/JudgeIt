package io.muzoo.ssc.rescore.web;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.service.AuthAccountService;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.CreateExportInput;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.GenerateReportInput;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.JsonDownload;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.PdfDownload;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.RemediationExportSummary;
import io.muzoo.ssc.rescore.service.ProductionReportAndExportService.ReportSummary;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/engagements/{engagementId}")
public class ProductionReportExportController {

    public record GenerateReportRequest(
            String title,
            String executiveSummary,
            String scope,
            String methodology,
            String limitations) {}

    public record CreateRemediationExportRequest(
            String producerNamespace,
            UUID recipientTenantId) {}

    private final AuthAccountService authAccountService;
    private final ProductionReportAndExportService reportAndExportService;

    public ProductionReportExportController(
            AuthAccountService authAccountService,
            ProductionReportAndExportService reportAndExportService) {
        this.authAccountService = authAccountService;
        this.reportAndExportService = reportAndExportService;
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportSummary>> listReports(
            Authentication authentication,
            @PathVariable UUID engagementId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reportAndExportService.listReports(user, engagementId));
    }

    @PostMapping("/reports")
    public ResponseEntity<ReportSummary> generateReport(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestBody(required = false) GenerateReportRequest body) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        GenerateReportInput input = body == null
                ? null
                : new GenerateReportInput(
                        body.title(),
                        body.executiveSummary(),
                        body.scope(),
                        body.methodology(),
                        body.limitations());
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(reportAndExportService.generateReport(user, engagementId, input));
    }

    @PostMapping("/reports/{reportId}/approve")
    public ResponseEntity<ReportSummary> approveReport(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID reportId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reportAndExportService.approveReport(user, engagementId, reportId));
    }

    @GetMapping("/reports/{reportId}/pdf")
    public ResponseEntity<byte[]> downloadReportPdf(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID reportId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        PdfDownload download = reportAndExportService.downloadReportPdf(user, engagementId, reportId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(download.bytes());
    }

    @GetMapping("/exports")
    public ResponseEntity<List<RemediationExportSummary>> listExports(
            Authentication authentication,
            @PathVariable UUID engagementId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(reportAndExportService.listExports(user, engagementId));
    }

    @PostMapping("/exports/remediation")
    public ResponseEntity<RemediationExportSummary> createRemediationExport(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestBody(required = false) CreateRemediationExportRequest body) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        CreateExportInput input = body == null
                ? null
                : new CreateExportInput(body.producerNamespace(), body.recipientTenantId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(reportAndExportService.createRemediationExport(user, engagementId, input));
    }

    @GetMapping("/exports/{exportId}/download")
    public ResponseEntity<byte[]> downloadRemediationExport(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID exportId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        JsonDownload download = reportAndExportService.downloadRemediationExport(user, engagementId, exportId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(download.bytes());
    }
}
