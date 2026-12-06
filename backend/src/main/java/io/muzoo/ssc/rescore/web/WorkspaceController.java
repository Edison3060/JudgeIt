package io.muzoo.ssc.rescore.web;

import java.util.UUID;

import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.service.AuthAccountService;
import io.muzoo.ssc.rescore.service.WorkspaceService;
import io.muzoo.ssc.rescore.service.WorkspaceService.ClientSummary;
import io.muzoo.ssc.rescore.service.WorkspaceService.EngagementSummary;
import io.muzoo.ssc.rescore.service.WorkspaceService.WorkspaceView;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

    public record CreateClientRequest(String name) {}

    public record CreateEngagementRequest(
            UUID clientId,
            String name,
            Long sourceEngagementId,
            String issuerNamespace) {}

    private final AuthAccountService authAccountService;
    private final WorkspaceService workspaceService;

    public WorkspaceController(AuthAccountService authAccountService, WorkspaceService workspaceService) {
        this.authAccountService = authAccountService;
        this.workspaceService = workspaceService;
    }

    @GetMapping
    public ResponseEntity<WorkspaceView> getWorkspace(Authentication authentication) {
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(workspaceService.getWorkspace(user));
    }

    @PostMapping("/clients")
    public ResponseEntity<ClientSummary> createClient(
            Authentication authentication,
            @RequestBody CreateClientRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(workspaceService.createClient(user, body.name()));
    }

    @PostMapping("/engagements")
    public ResponseEntity<EngagementSummary> createEngagement(
            Authentication authentication,
            @RequestBody CreateEngagementRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        AuthenticatedUser user = authAccountService.requireActiveUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(workspaceService.createEngagement(
                        user,
                        body.clientId(),
                        body.name(),
                        body.sourceEngagementId(),
                        body.issuerNamespace()));
    }
}
