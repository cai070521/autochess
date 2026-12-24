package com.autochess.server.web;

public record ApiEnvelope<T>(boolean ok, String code, String message, T data, String requestId) {
    public static <T> ApiEnvelope<T> ok(T data, String requestId) {
        return new ApiEnvelope<>(true, "OK", "success", data, requestId);
    }
    public static <T> ApiEnvelope<T> fail(String code, String message, String requestId) {
        return new ApiEnvelope<>(false, code, message, null, requestId);
    }
}