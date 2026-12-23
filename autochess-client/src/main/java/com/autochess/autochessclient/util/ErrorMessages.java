package com.autochess.autochessclient.util;

import com.autochess.autochessclient.model.ApiError;

/** 错误码 → 中文提示，全工程唯一翻译点。 */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static String toUserMessage(ApiError e) {
        String base = switch (e.code()) {
            case BAD_CREDENTIALS -> "账号或密码错误，请检查后重试";
            case UNAUTHORIZED -> "登录已失效，请重新登录";
            case TIMEOUT -> "请求超时，请检查网络后重试";
            case NETWORK -> "网络不可用，请检查网络连接";
            case SERVER -> "服务器开小差了，请稍后重试";
            case VALIDATION -> "输入有误，请检查后重试";
            case UNKNOWN -> "未知错误，请稍后重试";
        };
        String detail = e.detail();
        return (detail == null || detail.isBlank()) ? base : base + "（" + detail + "）";
    }
}