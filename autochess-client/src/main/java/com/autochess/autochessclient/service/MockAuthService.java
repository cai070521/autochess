package com.autochess.autochessclient.service;

import com.autochess.autochessclient.model.ApiResult;
import com.autochess.autochessclient.model.AuthSession;
import com.autochess.autochessclient.model.ErrorCode;

import java.util.Map;
import java.util.function.BooleanSupplier;

/** Mock 登录：演示账号 player1 / 123456；账号 offline → 断网；账号 slow → 超时。 */
public class MockAuthService implements AuthService {

    private static final long LATENCY_MS = 450;   // 假装网络要 0.45 秒

    private static final Map<String, String> ACCOUNTS = Map.of(
            "player1", "123456",
            "player2", "123456");

    private final BooleanSupplier offlineFlag;
    private final BooleanSupplier timeoutFlag;

    public MockAuthService(BooleanSupplier offlineFlag, BooleanSupplier timeoutFlag) {
        this.offlineFlag = offlineFlag;
        this.timeoutFlag = timeoutFlag;
    }

    @Override
    public ApiResult<AuthSession> login(String username, String password) {
        sleep(LATENCY_MS);

        if (offlineFlag.getAsBoolean() || "offline".equalsIgnoreCase(username)) {
            return ApiResult.fail(ErrorCode.NETWORK, "mock: offline");
        }
        if (timeoutFlag.getAsBoolean() || "slow".equalsIgnoreCase(username)) {
            return ApiResult.fail(ErrorCode.TIMEOUT, "mock: timeout");
        }
        String expected = ACCOUNTS.get(username);
        if (expected == null || !expected.equals(password)) {
            return ApiResult.fail(ErrorCode.BAD_CREDENTIALS, "HTTP 401");
        }
        return ApiResult.ok(new AuthSession("mock-jwt." + username + ".d2", "P-0001", "测试玩家"));
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}