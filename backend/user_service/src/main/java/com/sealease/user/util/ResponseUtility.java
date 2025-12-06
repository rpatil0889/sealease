package com.sealease.user.util;

import com.sealease.user.model.response.ApiResponse;
import org.springframework.http.HttpStatus;

public final class ResponseUtility {

    public static <T> ApiResponse<T> badRequest(String message) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.BAD_REQUEST)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> notFound(String message) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.NOT_FOUND)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.OK)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> ok(String message) {
        return ok(message, null);
    }

    public static <T> ApiResponse<T> internalServerError(String message, String errorMessage) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message(message)
                .errorMessage(errorMessage)
                .build();
    }
}
