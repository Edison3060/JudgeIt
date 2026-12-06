package io.muzoo.ssc.judgeit.web.exception;

import io.muzoo.ssc.judgeit.web.dto.ApiEnvelope;
import io.muzoo.ssc.judgeit.web.dto.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiEnvelope<Void>> expected(ApiException error) {
        return safe(error.kind());
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class,
            MaxUploadSizeExceededException.class,
            MissingServletRequestPartException.class
    })
    public ResponseEntity<ApiEnvelope<Void>> invalidRequest(Exception ignored) {
        return safe(ApiErrorKind.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiEnvelope<Void>> unexpected(Exception ignored) {
        return safe(ApiErrorKind.INTERNAL_ERROR);
    }

    public ResponseEntity<ApiEnvelope<Void>> safe(ApiErrorKind kind) {
        return ResponseEntity.status(kind.status())
                .body(ApiEnvelope.failure(new ApiError(kind.name(), kind.safeMessage())));
    }
}
