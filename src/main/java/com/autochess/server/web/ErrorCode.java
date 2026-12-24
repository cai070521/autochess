package com.autochess.server.web;

public enum ErrorCode {
    UNAUTHORIZED("AUTH_401", "未认证或 Token 无效"),
    FORBIDDEN("AUTH_403", "无权访问"),
    BAD_REQUEST("REQ_400", "请求参数非法"),
    CONFLICT("CONFLICT_409", "并发冲突或资源冲突"),
    NOT_FOUND("NOT_FOUND_404", "资源不存在"),
    INTERNAL("SERVER_500", "服务内部错误");

    public final String code;
    public final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}