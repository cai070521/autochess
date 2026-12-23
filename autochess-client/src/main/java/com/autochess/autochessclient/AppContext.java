package com.autochess.autochessclient;

import com.autochess.autochessclient.model.AuthSession;
import com.autochess.autochessclient.service.AuthService;
import com.autochess.autochessclient.service.MockAssetService;
import com.autochess.autochessclient.service.MockAuthService;
import com.autochess.autochessclient.viewmodel.MainViewModel;
import com.autochess.autochessclient.viewmodel.SettingsViewModel;

/** 全局"服务台"：放服务、放当前登录的人、放 ViewModel 单例。 */
public final class AppContext {

    private static ClientSettings settings;
    private static AuthService authService;
    private static MockAssetService assetService;

    private static volatile AuthSession session;   // 当前登录的人

    private static MainViewModel mainViewModel;
    private static SettingsViewModel settingsViewModel;

    private AppContext() {
    }

    public static void init() {
        settings = new ClientSettings();
        authService = new MockAuthService(settings::simulateOffline, settings::simulateTimeout);
        assetService = new MockAssetService(
                settings::simulateOffline, settings::simulateTimeout, settings::simulateTokenExpired);
    }

    public static ClientSettings settings() { return settings; }
    public static AuthService auth() { return authService; }
    public static MockAssetService assets() { return assetService; }
    public static AuthSession session() { return session; }
    public static void setSession(AuthSession s) { session = s; }
    public static void logout() { session = null; }

    public static MainViewModel mainViewModel() {
        if (mainViewModel == null) mainViewModel = new MainViewModel();
        return mainViewModel;
    }

    public static SettingsViewModel settingsViewModel() {
        if (settingsViewModel == null) settingsViewModel = new SettingsViewModel();
        return settingsViewModel;
    }
}