package com.autochess.autochessclient;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/** 本地设置 + Mock 调试开关。D2 只在内存里，重启恢复默认。 */
public class ClientSettings {

    public static final String CLIENT_VERSION = "0.2.0-d2";
    public static final String CONFIG_VERSION = "cfg-0001";

    private final BooleanProperty soundOn = new SimpleBooleanProperty(true);

    // 以下 4 个只是演示用，真实环境应隐藏
    private final BooleanProperty simulateOffline = new SimpleBooleanProperty(false);
    private final BooleanProperty simulateTimeout = new SimpleBooleanProperty(false);
    private final BooleanProperty simulateTokenExpired = new SimpleBooleanProperty(false);
    private final BooleanProperty simulateEmptyHeroes = new SimpleBooleanProperty(false);

    public BooleanProperty soundOnProperty() { return soundOn; }
    public BooleanProperty simulateOfflineProperty() { return simulateOffline; }
    public BooleanProperty simulateTimeoutProperty() { return simulateTimeout; }
    public BooleanProperty simulateTokenExpiredProperty() { return simulateTokenExpired; }
    public BooleanProperty simulateEmptyHeroesProperty() { return simulateEmptyHeroes; }

    public boolean simulateOffline() { return simulateOffline.get(); }
    public boolean simulateTimeout() { return simulateTimeout.get(); }
    public boolean simulateTokenExpired() { return simulateTokenExpired.get(); }
    public boolean simulateEmptyHeroes() { return simulateEmptyHeroes.get(); }
}