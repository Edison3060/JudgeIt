package io.muzoo.ssc.rescore.web;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import io.muzoo.ssc.rescore.ingest.ResearchEvidenceParser;
import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.service.AuthAccountService;
import io.muzoo.ssc.rescore.service.ProductionEvidenceService;
import io.muzoo.ssc.rescore.service.ProductionEvidenceService.DispositionView;
import io.muzoo.ssc.rescore.service.ProductionEvidenceService.EvidenceDetail;
import io.muzoo.ssc.rescore.service.ProductionEvidenceService.EvidenceSummary;
import io.muzoo.ssc.rescore.service.ProductionImportService;
import io.muzoo.ssc.rescore.service.ProductionImportService.ImportBatchSummary;
import io.muzoo.ssc.rescore.service.ProductionImportService.ImportReceipt;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/engagements/{engagementId}")
public class ProductionImportController {

    public record DispositionRequest(String disposition) {}

    private final AuthAccountService authAccountService;
    private final ProductionImportService importService;
    private final ProductionEvidenceService evidenceService;

    public ProductionImportController(
            AuthAccountService authAccountService,
            ProductionImportService importService,
            ProductionEvidenceService evidenceService) {
        this.authAccountService = authAccountService;
        this.importService = importService;
        this.evidenceService = evidenceService;
    }

    @PostMapping(value = "/imports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportReceipt> uploadMultipart(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestParam("file") MultipartFile file) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        if (file == null || file.isEmpty() || file.getSize() > ResearchEvidenceParser.MAX_BYTES) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        final byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        ImportReceipt receipt = importService.importEvidence(user, engagementId, file.getOriginalFilename(), bytes);
        HttpStatus status = receipt.repeatedFile() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .cacheControl(CacheControl.noStore())
                .body(receipt);
    }

    @PostMapping(
            value = "/imports",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<ImportReceipt> uploadRaw(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestHeader(value = "X-Filename", required = false) String filename,
            @RequestBody(required = false) byte[] rawBytes) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        if (rawBytes == null || rawBytes.length == 0 || rawBytes.length > ResearchEvidenceParser.MAX_BYTES) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        ImportReceipt receipt = importService.importEvidence(user, engagementId, filename, rawBytes);
        HttpStatus status = receipt.repeatedFile() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .cacheControl(CacheControl.noStore())
                .body(receipt);
    }

    @GetMapping("/imports")
    public ResponseEntity<List<ImportBatchSummary>> listImports(
            Authentication authentication,
            @PathVariable UUID engagementId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(importService.listImports(user, engagementId));
    }

    @GetMapping("/evidence")
    public ResponseEntity<List<EvidenceSummary>> listEvidence(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestParam(value = "disposition", required = false) String disposition) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(evidenceService.listEvidence(user, engagementId, disposition));
    }

    @GetMapping("/evidence/{sourceLogId}")
    public ResponseEntity<EvidenceDetail> getEvidenceDetail(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID sourceLogId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(evidenceService.getEvidenceDetail(user, engagementId, sourceLogId));
    }

    @PutMapping("/evidence/{sourceLogId}/disposition")
    public ResponseEntity<DispositionView> updateDisposition(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID sourceLogId,
            @RequestBody DispositionRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(evidenceService.updateDisposition(user, engagementId, sourceLogId, body.disposition()));
    }
}
