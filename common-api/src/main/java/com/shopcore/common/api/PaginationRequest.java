package com.shopcore.common.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Tum listeleme isteklerinde ortak sayfalama bilgisi.
 * number 1'den baslar (Spring'in Pageable'i 0'dan baslar, cevirme burada yapilir).
 */
public record PaginationRequest(
        @Min(value = 1, message = "Page number must be at least 1") Integer number,
        @Min(value = 1, message = "Page size must be at least 1")
        @Max(value = 100, message = "Page size must be at most 100") Integer size
) {
    public static final int DEFAULT_NUMBER = 1;
    public static final int DEFAULT_SIZE = 10;

    /** request null ise veya alanlar bossa varsayilanlarla Pageable uretir. */
    public static Pageable toPageable(PaginationRequest request, Sort sort) {
        int number = request == null || request.number() == null ? DEFAULT_NUMBER : request.number();
        int size = request == null || request.size() == null ? DEFAULT_SIZE : request.size();
        return PageRequest.of(number - 1, size, sort);
    }
}
