package com.autochess.autochessclient.nav;

public enum FxmlView {
    LOGIN("/com/autochess/autochessclient/fxml/login.fxml", "登录"),
    MAIN("/com/autochess/autochessclient/fxml/main.fxml", "主界面"),
    POOL("/com/autochess/autochessclient/fxml/pool.fxml", "选池"),
    SHOP("/com/autochess/autochessclient/fxml/shop.fxml", "商店/准备"),
    BATTLE("/com/autochess/autochessclient/fxml/battle.fxml", "战斗"),
    RESULT("/com/autochess/autochessclient/fxml/result.fxml", "结算"),
    META("/com/autochess/autochessclient/fxml/meta.fxml", "局外"),
    PVE("/com/autochess/autochessclient/fxml/pve.fxml", "PVE"),
    PVP("/com/autochess/autochessclient/fxml/pvp.fxml", "PVP"),
    LEADERBOARD("/com/autochess/autochessclient/fxml/leaderboard.fxml", "排行"),
    SETTINGS("/com/autochess/autochessclient/fxml/settings.fxml", "设置");

    private final String fxmlPath;
    private final String title;

    FxmlView(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title = title;
    }

    public String fxmlPath() {
        return fxmlPath;
    }

    public String title() {
        return title;
    }
}