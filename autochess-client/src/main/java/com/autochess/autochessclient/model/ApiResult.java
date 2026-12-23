package com.autochess.autochessclient.model;

/** 结果包装：成功带 data，失败带 error（二选一）。 */
public final class ApiResult<T> {

    private final T data;
    private final ApiError error;

    private ApiResult(T data, ApiError error) {
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(data, null);
    }

    public static <T> ApiResult<T> fail(ErrorCode code, String detail) {
        return new ApiResult<>(null, new ApiError(code, detail, "mock-" + System.nanoTime()));
    }

    public boolean isOk() { return error == null; }
    public T data() { return data; }
    public ApiError error() { return error; }
}