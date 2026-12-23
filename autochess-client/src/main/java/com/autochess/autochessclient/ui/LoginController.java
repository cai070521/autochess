package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void onLogin() {
        String username = usernameField.getText();
        if (username == null || username.isBlank()) {
            errorLabel.setText("账号不能为空");
            return;
        }
        errorLabel.setText("");
        // D1 先 Mock 通过；D2 接真实登录接口
        Navigation.switchTo(FxmlView.MAIN);
    }
}