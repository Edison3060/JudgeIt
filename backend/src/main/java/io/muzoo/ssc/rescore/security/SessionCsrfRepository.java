package io.muzoo.ssc.rescore.security;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;

public final class SessionCsrfRepository implements CsrfTokenRepository {

    public static final String HEADER_NAME = "X-CSRF-Token";
    public static final String PARAMETER_NAME = "_csrf";
    private static final String SESSION_ATTR = "RESCORE_CSRF_TOKEN";
    private static final Pattern VALID_TOKEN = Pattern.compile("^[A-Za-z0-9_-]{43}$");

    private final SecureRandom random = new SecureRandom();

    @Override
    public CsrfToken generateToken(HttpServletRequest request) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new DefaultCsrfToken(HEADER_NAME, PARAMETER_NAME, token);
    }

    @Override
    public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        if (token == null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute(SESSION_ATTR);
            }
            return;
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_ATTR, token.getToken());
    }

    @Override
    public CsrfToken loadToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(SESSION_ATTR);
        if (value instanceof String token && VALID_TOKEN.matcher(token).matches()) {
            return new DefaultCsrfToken(HEADER_NAME, PARAMETER_NAME, token);
        }
        return null;
    }

    public CsrfToken ensureToken(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken existing = loadToken(request);
        if (existing != null) {
            return existing;
        }
        CsrfToken created = generateToken(request);
        saveToken(created, request, response);
        return created;
    }
}
