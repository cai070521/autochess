package com.autochess.autochessclient.viewmodel;

import com.autochess.autochessclient.AppContext;
import com.autochess.autochessclient.ClientSettings;
import com.autochess.autochessclient.model.AuthSession;

/** 设置页：读写 ClientSettings。 */
public class SettingsViewModel {

    private final ClientSettings settings = AppContext.settings();

    public boolean soundOn() { return settings.soundOnProperty().get(); }
    public void setSoundOn(boolean v) { settings.soundOnProperty().set(v); }

    public boolean simulateOffline() { return settings.simulateOffline(); }
    public void setSimulateOffline(boolean v) { settings.simulateOfflineProperty().set(v); }

    public boolean simulateTimeout() { return settings.simulateTimeout(); }
    public void setSimulateTimeout(boolean v) { settings.simulateTimeoutProperty().set(v); }

    public boolean simulateTokenExpired() { return settings.simulateTokenExpired(); }
    public void setSimulateTokenExpired(boolean v) { settings.simulateTokenExpiredProperty().set(v); }

    public boolean simulateEmptyHeroes() { return settings.simulateEmptyHeroes(); }
    public void setSimulateEmptyHeroes(boolean v) { settings.simulateEmptyHeroesProperty().set(v); }

    public String clientVersion() { return ClientSettings.CLIENT_VERSION; }
    public String configVersion() { return ClientSettings.CONFIG_VERSION; }

    public String playerName() {
        AuthSession s = AppContext.session();
        return s == null ? "未登录" : s.displayName();
    }
}