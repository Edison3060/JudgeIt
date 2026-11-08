package io.muzoo.ssc.judgeit.web.dto;

import io.muzoo.ssc.judgeit.web.exception.ApiException;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;

public record PageBounds(int page, int size, long total) {
    public PageBounds {
        if (page < 0 || page > 100000 || size < 1 || size > 100 || total < 0) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }

    public long offset() {
        return Math.multiplyExact((long) page, (long) size);
    }
}
