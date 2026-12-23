package com.autochess.autochessclient.viewmodel;

import com.autochess.autochessclient.AppContext;
import com.autochess.autochessclient.model.ApiError;
import com.autochess.autochessclient.model.AuthSession;
import com.autochess.autochessclient.util.ErrorMessages;
import com.autochess.autochessclient.util.Fx;
import com.autochess.autochessclient.util.FxTaskRunner;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LoginViewModel {

    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final BooleanProperty loading = new SimpleBooleanProperty(false);
    private final StringProperty errorMessage = new SimpleStringProperty("");

    private Runnable onLoginSuccess = () -> { };

    public LoginViewModel() {
        // 用户一改输入，就把旧错误清掉
        username.addListener((o, a, b) -> errorMessage.set(""));
        password.addListener((o, a, b) -> errorMessage.set(""));
    }

    public void setOnLoginSuccess(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    public void login() {
        Fx.assertFxThread();
        if (loading.get()) return;      // 防连点

        String u = username.get() == null ? "" : username.get().trim();
        String p = password.get() == null ? "" : password.get();

        if (u.isEmpty()) { errorMessage.set("请输入账号"); return; }
        if (p.isEmpty()) { errorMessage.set("请输入密码"); return; }

        errorMessage.set("");
        loading.set(true);

        FxTaskRunner.run(
                () -> AppContext.auth().login(u, p),   // 后台线程
                this::onSuccess,                        // FX 线程
                this::onFailure);                       // FX 线程
    }

    private void onSuccess(AuthSession session) {
        Fx.assertFxThread();
        loading.set(false);
        AppContext.setSession(session);
        onLoginSuccess.run();   // 跳哪由 Controller 决定
    }

    private void onFailure(ApiError error) {
        Fx.assertFxThread();
        loading.set(false);
        errorMessage.set(ErrorMessages.toUserMessage(error));
    }

    public StringProperty usernameProperty() { return username; }
    public StringProperty passwordProperty() { return password; }
    public BooleanProperty loadingProperty() { return loading; }
    public StringProperty errorMessageProperty() { return errorMessage; }
}