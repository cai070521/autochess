package com.autochess.autochessclient.model;

import java.util.Objects;

public record ApiError(ErrorCode code, String detail, String requestId) {
    public ApiError {
        Objects.requireNonNull(code, "code");
    }
}