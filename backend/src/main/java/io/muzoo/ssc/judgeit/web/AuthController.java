package io.muzoo.ssc.judgeit.web;

import java.util.UUID;

import io.muzoo.ssc.judgeit.security.AuthenticatedUser;
import io.muzoo.ssc.judgeit.security.SessionCsrfRepository;
import io.muzoo.ssc.judgeit.service.AuthAccountService;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    public record CsrfResponse(String headerName, String token) {}

    public record RegisterRequest(String email, String displayName, String password, String organizationName) {}

    public record RegisterResponse(String message) {}

    public record LoginRequest(String email, String password) {}

    public record SessionView(
            boolean authenticated,
            UUID userId,
            String email,
            String displayName,
            UUID organizationId,
            String organizationName,
            String role,
            String csrfToken) {}

    private final AuthAccountService authAccountService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionCsrfRepository csrfTokenRepository;

    public AuthController(
            AuthAccountService authAccountService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionCsrfRepository csrfTokenRepository) {
        this.authAccountService = authAccountService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @GetMapping("/api/auth/csrf")
    public ResponseEntity<CsrfResponse> csrf(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken token = csrfTokenRepository.ensureToken(request, response);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new CsrfResponse(token.getHeaderName(), token.getToken()));
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest body) {
        if (body == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        authAccountService.register(body.email(), body.displayName(), body.password(), body.organizationName());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .cacheControl(CacheControl.noStore())
                .body(new RegisterResponse(
                        "If that email is available, your account has been created. You can now sign in."));
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<SessionView> login(
            @RequestBody LoginRequest body,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (body == null || body.email() == null || body.email().isBlank()
                || body.password() == null || body.password().isEmpty()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        Authentication authenticated;
        try {
            authenticated = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(body.email().trim(), body.password()));
        } catch (AuthenticationException ex) {
            throw new ApiException(ApiErrorKind.UNAUTHENTICATED);
        }

        if (!(authenticated.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new ApiException(ApiErrorKind.UNAUTHENTICATED);
        }

        HttpSession session = request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authenticated);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        CsrfToken freshCsrf = csrfTokenRepository.generateToken(request);
        csrfTokenRepository.saveToken(freshCsrf, request, response);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(toView(user, freshCsrf.getToken()));
    }

    @GetMapping("/api/session")
    public ResponseEntity<SessionView> session(
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {
        AuthenticatedUser user;
        try {
            user = authAccountService.requireActiveUser(authentication);
        } catch (ApiException ex) {
            SecurityContextHolder.clearContext();
            HttpSession existing = request.getSession(false);
            if (existing != null) {
                existing.invalidate();
            }
            throw ex;
        }
        CsrfToken csrf = csrfTokenRepository.ensureToken(request, response);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(toView(user, csrf.getToken()));
    }

    @PostMapping({"/api/session/logout", "/api/auth/logout"})
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession existing = request.getSession(false);
        if (existing != null) {
            existing.invalidate();
        }
        ResponseCookie expiredSession = ResponseCookie.from("JSESSIONID", "")
                .path("/")
                .httpOnly(true)
                .sameSite("Lax")
                .secure(request.isSecure())
                .maxAge(0)
                .build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, expiredSession.toString())
                .cacheControl(CacheControl.noStore())
                .build();
    }

    private static SessionView toView(AuthenticatedUser user, String csrfToken) {
        return new SessionView(
                true,
                user.userId(),
                user.email(),
                user.displayName(),
                user.organizationId(),
                user.organizationName(),
                user.role(),
                csrfToken);
    }
}
