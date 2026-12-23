package com.autochess.autochessclient.util;

import javafx.application.Platform;

import java.util.concurrent.atomic.AtomicInteger;

/** 线程纪律：UI 只能在 FX 线程改；违规立刻抛错。 */
public final class Fx {

    private static final AtomicInteger VIOLATIONS = new AtomicInteger();

    private Fx() {
    }

    public static void assertFxThread() {
        if (!Platform.isFxApplicationThread()) {
            VIOLATIONS.incrementAndGet();
            throw new IllegalStateException(
                    "UI 状态必须在 FX Application Thread 更新，当前线程: " + Thread.currentThread().getName());
        }
    }

    /** 不在 FX 线程就切回去；已在 FX 线程直接执行。 */
    public static void runLater(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(() -> {
                assertFxThread();
                action.run();
            });
        }
    }

    public static int violations() { return VIOLATIONS.get(); }

    /** 启动自检：FX 线程放行，后台线程必须被拦住。 */
    public static void selfCheck() {
        assertFxThread();
        boolean[] blocked = {false};
        Thread t = new Thread(() -> {
            try {
                assertFxThread();
            } catch (IllegalStateException expected) {
                blocked[0] = true;
            }
        }, "fx-assert-selfcheck");
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        VIOLATIONS.set(0);
        System.out.println(blocked[0]
                ? "[D2] FX 线程断言自检通过：FX 线程放行，后台线程被拦截"
                : "[D2][WARN] FX 线程断言自检失败");
    }
}