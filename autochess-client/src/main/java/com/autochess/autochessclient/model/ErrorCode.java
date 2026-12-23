package com.autochess.autochessclient.model;

/** D2 本地错误码；D3 起和 C 的统一错误 envelope（code 字段）一一映射。 */
public enum ErrorCode {
    BAD_CREDENTIALS,   // 账号/密码错（401）
    UNAUTHORIZED,      // Token 失效（401）
    TIMEOUT,           // 超时
    NETWORK,           // 断网/连不上
    SERVER,            // 5xx
    VALIDATION,        // 输入校验
    UNKNOWN
}