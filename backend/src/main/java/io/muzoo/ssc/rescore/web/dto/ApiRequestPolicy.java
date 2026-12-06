package io.muzoo.ssc.rescore.web.dto;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;

public final class ApiRequestPolicy {
    public static final int MAX_JSON_BYTES = 1_048_576;

    private ApiRequestPolicy() {}

    public static String verifiedUtf8(byte[] payload) {
        if (payload == null || payload.length > MAX_JSON_BYTES) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(payload)).toString();
        } catch (CharacterCodingException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }

    public enum SourceReviewState { APPROVED, EXPORTED }

    public static SourceReviewState sourceReviewState(String supplied) {
        if (supplied == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        try {
            return SourceReviewState.valueOf(supplied);
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }
}
