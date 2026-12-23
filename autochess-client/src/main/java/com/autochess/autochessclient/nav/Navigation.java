package com.autochess.autochessclient.nav;

public final class Navigation {

    private static StageManager stageManager;

    private Navigation() {
    }

    public static void init(StageManager manager) {
        stageManager = manager;
    }

    public static void switchTo(FxmlView view) {
        if (stageManager == null) {
            throw new IllegalStateException("Navigation 尚未初始化");
        }
        stageManager.switchTo(view);
    }
}
