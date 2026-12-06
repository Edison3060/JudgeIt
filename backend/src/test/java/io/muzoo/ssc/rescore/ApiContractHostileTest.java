package io.muzoo.ssc.rescore;

import java.nio.charset.StandardCharsets;

import io.muzoo.ssc.rescore.web.dto.ApiEnvelope;
import io.muzoo.ssc.rescore.web.dto.ApiError;
import io.muzoo.ssc.rescore.web.dto.ApiRequestPolicy;
import io.muzoo.ssc.rescore.web.dto.PageBounds;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import io.muzoo.ssc.rescore.web.exception.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiContractHostileTest {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void rejectsOversizedAndInvalidUtf8AndUnknownEnum() {
        assertEquals("{}", ApiRequestPolicy.verifiedUtf8("{}".getBytes(StandardCharsets.UTF_8)));
        ApiException oversized = assertThrows(ApiException.class, () ->
                ApiRequestPolicy.verifiedUtf8(new byte[ApiRequestPolicy.MAX_JSON_BYTES + 1]));
        assertEquals(ApiErrorKind.BAD_REQUEST, oversized.kind());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class, () ->
                ApiRequestPolicy.verifiedUtf8(new byte[]{(byte) 0xc3, (byte) 0x28})).kind());
        assertEquals(ApiRequestPolicy.SourceReviewState.APPROVED,
                ApiRequestPolicy.sourceReviewState("APPROVED"));
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class, () ->
                ApiRequestPolicy.sourceReviewState("SUPERADMIN")).kind());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class, () ->
                ApiRequestPolicy.sourceReviewState(null)).kind());
    }

    @Test
    void rejectsUnboundedPaginationAndInconsistentEnvelopes() {
        assertEquals(10000000L, new PageBounds(100000, 100, 1).offset());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class,
                () -> new PageBounds(-1, 20, 0)).kind());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class,
                () -> new PageBounds(0, 101, 0)).kind());
        assertEquals(ApiErrorKind.BAD_REQUEST, assertThrows(ApiException.class,
                () -> new PageBounds(100001, 20, 0)).kind());
        assertThrows(IllegalArgumentException.class, () ->
                new ApiEnvelope<>("v2", "data", null));
        assertThrows(IllegalArgumentException.class, () ->
                new ApiEnvelope<>("v1", "data", new ApiError("BAD_REQUEST", "Invalid request")));
        assertThrows(IllegalArgumentException.class, () ->
                new ApiEnvelope<>("v1", null, null));
    }

    @Test
    void mapsAllExpectedStatusesAndScrubsSensitiveFailures() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        for (ApiErrorKind kind : ApiErrorKind.values()) {
            ResponseEntity<ApiEnvelope<Void>> result = handler.safe(kind);
            assertEquals(kind.status().value(), result.getStatusCode().value());
            assertEquals(kind.name(), result.getBody().error().code());
            assertEquals(kind.safeMessage(), result.getBody().error().message());
        }
        ResponseEntity<ApiEnvelope<Void>> sanitized = handler.unexpected(
                new IllegalStateException("jdbc:postgresql://localhost password=secret SQLException stacktrace"));
        assertEquals(500, sanitized.getStatusCode().value());
        String json = mapper.writeValueAsString(sanitized.getBody());
        assertTrue(json.contains("INTERNAL_ERROR"));
        assertFalse(json.contains("secret"));
        assertFalse(json.contains("SQLException"));
        assertFalse(json.contains("jdbc:"));
        assertFalse(json.contains("stacktrace"));
    }
}
