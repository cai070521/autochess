package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.AppContext;
import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.viewmodel.SettingsViewModel;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;

import java.util.function.Consumer;

public class SettingsController {

    @FXML private CheckBox soundCheck;
    @FXML private CheckBox offlineCheck;
    @FXML private CheckBox timeoutCheck;
    @FXML private CheckBox tokenExpiredCheck;
    @FXML private CheckBox emptyHeroesCheck;
    @FXML private Label playerLabel;
    @FXML private Label versionLabel;

    private SettingsViewModel viewModel;

    @FXML
    private void initialize() {
        viewModel = AppContext.settingsViewModel();

        bindToggle(soundCheck, viewModel.soundOn(), viewModel::setSoundOn);
        bindToggle(offlineCheck, viewModel.simulateOffline(), viewModel::setSimulateOffline);
        bindToggle(timeoutCheck, viewModel.simulateTimeout(), viewModel::setSimulateTimeout);
        bindToggle(tokenExpiredCheck, viewModel.simulateTokenExpired(), viewModel::setSimulateTokenExpired);
        bindToggle(emptyHeroesCheck, viewModel.simulateEmptyHeroes(), viewModel::setSimulateEmptyHeroes);

        playerLabel.setText("当前玩家：" + viewModel.playerName() + " ｜ 数据源：Mock（无真实网络）");
        versionLabel.setText("客户端 " + viewModel.clientVersion()
                + " ｜ 配置版本 " + viewModel.configVersion());
    }

    /** 设初值 + 一变就写回。不用 bindBidirectional，因为每次进页面都会重建 Controller。 */
    private void bindToggle(CheckBox box, boolean initial, Consumer<Boolean> setter) {
        box.setSelected(initial);
        box.selectedProperty().addListener((o, oldV, newV) -> setter.accept(newV));
    }

    @FXML private void backToMain() { Navigation.switchTo(FxmlView.MAIN); }
    @FXML private void onLogout() { AppContext.logout(); Navigation.switchTo(FxmlView.LOGIN); }
}