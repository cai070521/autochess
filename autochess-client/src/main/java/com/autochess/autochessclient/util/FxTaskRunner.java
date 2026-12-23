package com.autochess.autochessclient.util;

import com.autochess.autochessclient.model.ApiError;
import com.autochess.autochessclient.model.ApiResult;
import com.autochess.autochessclient.model.ErrorCode;
import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 后台干活，结果切回 FX 线程。
 * work 在工作线程执行（允许 sleep/阻塞）；onSuccess/onFailure 一定在 FX 线程。
 */
public final class FxTaskRunner {

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "fx-task");
        t.setDaemon(true);
        return t;
    });

    private FxTaskRunner() {
    }

    public static <T> void run(Supplier<ApiResult<T>> work,
                               Consumer<T> onSuccess,
                               Consumer<ApiError> onFailure) {
        CompletableFuture.supplyAsync(work, POOL).whenComplete((result, ex) -> {
            ApiResult<T> safe = (ex != null || result == null)
                    ? ApiResult.fail(ErrorCode.UNKNOWN, rootMessage(ex))
                    : result;

            Platform.runLater(() -> {
                Fx.assertFxThread();
                if (safe.isOk()) {
                    onSuccess.accept(safe.data());
                } else {
                    onFailure.accept(safe.error());
                }
            });
        });
    }

    private static String rootMessage(Throwable ex) {
        if (ex == null) return null;
        Throwable t = (ex instanceof CompletionException && ex.getCause() != null) ? ex.getCause() : ex;
        return t.getClass().getSimpleName() + ": " + t.getMessage();
    }
}