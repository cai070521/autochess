module com.autochess.autochessclient {
    requires javafx.controls;
    requires javafx.fxml;

    exports com.autochess.autochessclient;

    // FXML 反射创建 Controller 必须打开 ui 包
    opens com.autochess.autochessclient.ui to javafx.fxml;
}