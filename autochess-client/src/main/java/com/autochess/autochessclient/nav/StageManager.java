package com.autochess.autochessclient.nav;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

public class StageManager {

    // 竖屏设计基准（9:16）；桌面验收用 540x960
    private static final double WINDOW_WIDTH = 540;
    private static final double WINDOW_HEIGHT = 960;
    private static final double MIN_WIDTH = 360;
    private static final double MIN_HEIGHT = 640;

    private final Stage primaryStage;

    public StageManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void switchTo(FxmlView view) {
        try {
            URL fxmlUrl = getClass().getResource(view.fxmlPath());
            if (fxmlUrl == null) {
                throw new IllegalStateException("找不到 FXML: " + view.fxmlPath());
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            // 屏幕可用高度不足时按比例缩，避免竖屏窗口超出任务栏
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            double height = Math.min(WINDOW_HEIGHT, bounds.getHeight() * 0.92);
            double width = height * (WINDOW_WIDTH / WINDOW_HEIGHT);

            Scene scene = new Scene(root, width, height);

            URL cssUrl = getClass().getResource(
                    "/com/autochess/autochessclient/css/app.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setTitle("自走棋 MVP — " + view.title());
            primaryStage.setMinWidth(MIN_WIDTH);
            primaryStage.setMinHeight(MIN_HEIGHT);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            throw new UncheckedIOException("加载视图失败: " + view.fxmlPath(), e);
        }
    }
}
