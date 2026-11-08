package io.muzoo.ssc.judgeit.web.exception;

import org.springframework.http.HttpStatus;

public enum ApiErrorKind {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Request forbidden"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    CONFLICT(HttpStatus.CONFLICT, "Request conflicts with current state"),
    UNPROCESSABLE_ENTITY(HttpStatus.UNPROCESSABLE_ENTITY, "Request cannot be processed"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Request could not be processed");

    private final HttpStatus status;
    private final String safeMessage;

    ApiErrorKind(HttpStatus status, String safeMessage) {
        this.status = status;
        this.safeMessage = safeMessage;
    }

    public HttpStatus status() { return status; }
    public String safeMessage() { return safeMessage; }
}
