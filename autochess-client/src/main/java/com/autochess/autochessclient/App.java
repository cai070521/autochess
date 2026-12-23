package com.autochess.autochessclient;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.nav.StageManager;
import com.autochess.autochessclient.util.Fx;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        AppContext.init();        // ← 新增：建 Mock 服务和本地设置
        Fx.selfCheck();           // ← 新增：FX 线程断言自检
        Navigation.init(new StageManager(stage));
        Navigation.switchTo(FxmlView.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
