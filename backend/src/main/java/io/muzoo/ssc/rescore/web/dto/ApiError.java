package io.muzoo.ssc.rescore.web.dto;

import java.util.Objects;

public record ApiError(String code, String message) {
    public ApiError {
        Objects.requireNonNull(code);
        Objects.requireNonNull(message);
    }
}
