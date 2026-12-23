package com.autochess.autochessclient.service;

import com.autochess.autochessclient.model.ApiResult;
import com.autochess.autochessclient.model.ErrorCode;
import com.autochess.autochessclient.model.PlayerAsset;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Mock 资产服务：内存数据 + 本地"推送"。 */
public class MockAssetService implements AssetService {

    private static final long LATENCY_MS = 400;

    private final BooleanSupplier offlineFlag;
    private final BooleanSupplier timeoutFlag;
    private final BooleanSupplier tokenExpiredFlag;

    private final List<Consumer<PlayerAsset>> listeners = new CopyOnWriteArrayList<>();

    private volatile PlayerAsset current = new PlayerAsset("P-0001", "测试玩家", 100, 1, 0, 10);

    public MockAssetService(BooleanSupplier offlineFlag,
                            BooleanSupplier timeoutFlag,
                            BooleanSupplier tokenExpiredFlag) {
        this.offlineFlag = offlineFlag;
        this.timeoutFlag = timeoutFlag;
        this.tokenExpiredFlag = tokenExpiredFlag;
    }

    @Override
    public ApiResult<PlayerAsset> fetch(String token) {
        sleep(LATENCY_MS);

        if (offlineFlag.getAsBoolean()) {
            return ApiResult.fail(ErrorCode.NETWORK, "mock: offline");
        }
        if (timeoutFlag.getAsBoolean()) {
            return ApiResult.fail(ErrorCode.TIMEOUT, "mock: timeout");
        }
        if (token == null || token.isBlank()) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "no token");
        }
        if (tokenExpiredFlag.getAsBoolean()) {
            return ApiResult.fail(ErrorCode.UNAUTHORIZED, "mock: token expired");
        }
        return ApiResult.ok(current);
    }

    @Override
    public void subscribe(Consumer<PlayerAsset> listener) {
        listeners.add(listener);
    }

    /** 仅 Mock：模拟服务端加金币并通知订阅者。 */
    public void mockGainGold(int delta) {
        PlayerAsset next = current.withGold(current.gold() + delta);
        current = next;
        listeners.forEach(l -> l.accept(next));
    }

    /** 仅 Mock：模拟服务端升级并通知订阅者。 */
    public void mockLevelUp() {
        PlayerAsset next = current.withLevel(current.level() + 1);
        current = next;
        listeners.forEach(l -> l.accept(next));
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}