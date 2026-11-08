package io.muzoo.ssc.judgeit.web.dto;

import java.util.Objects;

public record ApiError(String code, String message) {
    public ApiError {
        Objects.requireNonNull(code);
        Objects.requireNonNull(message);
    }
}
