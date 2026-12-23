package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import javafx.fxml.FXML;

public class PlaceholderController {

    @FXML
    private void backToMain() {
        Navigation.switchTo(FxmlView.MAIN);
    }

    @FXML
    private void backToLogin() {
        Navigation.switchTo(FxmlView.LOGIN);
    }
}