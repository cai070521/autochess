package com.autochess.server.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private String rid(HttpServletRequest req) {
        Object v = req.getAttribute("requestId");
        return v == null ? "-" : v.toString();
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiEnvelope<Void>> handleApi(ApiException ex, HttpServletRequest req) {
        return ResponseEntity.status(ex.status)
                .body(ApiEnvelope.fail(ex.errorCode.code, ex.getMessage(), rid(req)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiEnvelope<Void>> handleValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(ApiEnvelope.fail(ErrorCode.BAD_REQUEST.code, "参数校验失败", rid(req)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiEnvelope<Void>> handleOther(Exception ex, HttpServletRequest req) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiEnvelope.fail(ErrorCode.INTERNAL.code, "服务内部错误", rid(req)));
    }
}