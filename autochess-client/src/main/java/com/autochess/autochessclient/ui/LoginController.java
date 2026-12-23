package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.viewmodel.LoginViewModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private ProgressIndicator loginSpinner;
    @FXML private Label errorLabel;

    private final LoginViewModel viewModel = new LoginViewModel();

    @FXML
    private void initialize() {
        viewModel.setOnLoginSuccess(() -> Navigation.switchTo(FxmlView.MAIN));

        // 输入框 ←→ ViewModel 双向绑定
        usernameField.textProperty().bindBidirectional(viewModel.usernameProperty());
        passwordField.textProperty().bindBidirectional(viewModel.passwordProperty());

        // 错误文字：有内容才显示
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());
        errorLabel.visibleProperty().bind(viewModel.errorMessageProperty().isNotEmpty());
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());

        // Loading：按钮禁用 + 文案换掉 + 转圈
        loginButton.disableProperty().bind(viewModel.loadingProperty());
        loginButton.textProperty().bind(
                Bindings.when(viewModel.loadingProperty()).then("登录中…").otherwise("登录"));
        loginSpinner.visibleProperty().bind(viewModel.loadingProperty());
        loginSpinner.managedProperty().bind(loginSpinner.visibleProperty());
    }

    @FXML
    private void onLogin() {
        viewModel.login();
    }
}