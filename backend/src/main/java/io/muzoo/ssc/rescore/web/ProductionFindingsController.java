package io.muzoo.ssc.rescore.web;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.service.AuthAccountService;
import io.muzoo.ssc.rescore.service.ProductionFindingsService;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.CreateFindingInput;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.FindingDetail;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.FindingSummary;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.SlaPolicyView;
import io.muzoo.ssc.rescore.service.ProductionFindingsService.UpdateFindingInput;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/engagements/{engagementId}")
public class ProductionFindingsController {

    public record CreateFindingRequest(
            String title,
            String assetRef,
            String description,
            String impact,
            String remediation,
            List<UUID> sourceLogIds,
            String cvssVector,
            String priority,
            String priorityRationale) {}

    public record UpdateFindingRequest(
            String title,
            String assetRef,
            String description,
            String impact,
            String remediation,
            List<UUID> sourceLogIds) {}

    public record CvssRequest(String vector) {}

    public record ReferenceRequest(String type, String identifier) {}

    public record PriorityRequest(String priority, String rationale) {}

    public record TransitionRequest(String targetStatus) {}

    public record ExtendSlaRequest(Instant dueAt, String rationale) {}

    private final AuthAccountService authAccountService;
    private final ProductionFindingsService findingsService;

    public ProductionFindingsController(
            AuthAccountService authAccountService,
            ProductionFindingsService findingsService) {
        this.authAccountService = authAccountService;
        this.findingsService = findingsService;
    }

    @GetMapping("/findings")
    public ResponseEntity<List<FindingSummary>> listFindings(
            Authentication authentication,
            @PathVariable UUID engagementId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.listFindings(user, engagementId));
    }

    @PostMapping("/findings")
    public ResponseEntity<FindingDetail> createFinding(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @RequestBody CreateFindingRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        FindingDetail created = findingsService.createFinding(
                user,
                engagementId,
                new CreateFindingInput(
                        body.title(),
                        body.assetRef(),
                        body.description(),
                        body.impact(),
                        body.remediation(),
                        body.sourceLogIds(),
                        body.cvssVector(),
                        body.priority(),
                        body.priorityRationale()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(created);
    }

    @GetMapping("/findings/{findingId}")
    public ResponseEntity<FindingDetail> getFinding(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.getFinding(user, engagementId, findingId));
    }

    @PutMapping("/findings/{findingId}")
    public ResponseEntity<FindingDetail> updateDraft(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody UpdateFindingRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        FindingDetail updated = findingsService.updateDraftFinding(
                user,
                engagementId,
                findingId,
                new UpdateFindingInput(
                        body.title(),
                        body.assetRef(),
                        body.description(),
                        body.impact(),
                        body.remediation(),
                        body.sourceLogIds()));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(updated);
    }

    @PutMapping("/findings/{findingId}/cvss")
    public ResponseEntity<FindingDetail> recordCvss(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody CvssRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.recordCvss(user, engagementId, findingId, body.vector()));
    }

    @PostMapping("/findings/{findingId}/references")
    public ResponseEntity<FindingDetail> addReference(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody ReferenceRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(findingsService.addReference(user, engagementId, findingId, body.type(), body.identifier()));
    }

    @PutMapping("/findings/{findingId}/priority")
    public ResponseEntity<FindingDetail> overridePriority(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody PriorityRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.overridePriority(
                        user, engagementId, findingId, body.priority(), body.rationale()));
    }

    @PostMapping("/findings/{findingId}/transition")
    public ResponseEntity<FindingDetail> transitionStatus(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody TransitionRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.transitionStatus(user, engagementId, findingId, body.targetStatus()));
    }

    @PostMapping("/findings/{findingId}/sla/extensions")
    public ResponseEntity<FindingDetail> extendSla(
            Authentication authentication,
            @PathVariable UUID engagementId,
            @PathVariable UUID findingId,
            @RequestBody ExtendSlaRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(findingsService.extendSla(user, engagementId, findingId, body.dueAt(), body.rationale()));
    }

    @GetMapping("/sla-policies")
    public ResponseEntity<List<SlaPolicyView>> listSlaPolicies(
            Authentication authentication,
            @PathVariable UUID engagementId) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(findingsService.listSlaPolicies(user, engagementId));
    }
}
