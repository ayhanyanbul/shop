package com.shopcore.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        int status,
        String message,
        T data,
        Map<String, String> errors,
        Instant timestamp
) {

    public static final String DEFAULT_MESSAGE = "common.success";

    public static <T> ApiResponse<T> ok(T data) {
        return ok(DEFAULT_MESSAGE, data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, 200, message, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(true, 201, "common.created", data, null, Instant.now());
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        return error(status, message, null);
    }

    public static <T> ApiResponse<T> error(int status, String message, Map<String, String> errors) {
        return new ApiResponse<>(false, status, message, null, errors, Instant.now());
    }

    public ApiResponse<T> withMessage(String newMessage) {
        return new ApiResponse<>(success, status, newMessage, data, errors, timestamp);
    }
}
