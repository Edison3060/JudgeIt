package io.muzoo.ssc.judgeit.web.dto;

import java.util.Objects;

public record ApiEnvelope<T>(String version, T data, ApiError error) {
    public ApiEnvelope {
        if (!"v1".equals(version) || (data == null) == (error == null)) {
            throw new IllegalArgumentException("INVALID_API_ENVELOPE");
        }
    }

    public static <T> ApiEnvelope<T> success(T data) {
        return new ApiEnvelope<>("v1", Objects.requireNonNull(data), null);
    }

    public static ApiEnvelope<Void> failure(ApiError error) {
        return new ApiEnvelope<>("v1", null, Objects.requireNonNull(error));
    }
}
