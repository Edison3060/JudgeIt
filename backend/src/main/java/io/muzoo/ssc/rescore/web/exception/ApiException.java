package io.muzoo.ssc.rescore.web.exception;

import java.util.Objects;

public final class ApiException extends RuntimeException {
    private final ApiErrorKind kind;

    public ApiException(ApiErrorKind kind) {
        super(Objects.requireNonNull(kind).name());
        this.kind = kind;
    }

    public ApiErrorKind kind() { return kind; }
}
