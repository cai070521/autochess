package com.autochess.autochessclient;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.nav.StageManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navigation.init(new StageManager(stage));
        Navigation.switchTo(FxmlView.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
