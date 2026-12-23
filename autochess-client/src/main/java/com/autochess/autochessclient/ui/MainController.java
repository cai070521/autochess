package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.AppContext;
import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.viewmodel.HeroItemViewModel;
import com.autochess.autochessclient.viewmodel.MainViewModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private Label playerNameLabel;
    @FXML private Label goldLabel;
    @FXML private Label levelLabel;
    @FXML private Label gemsLabel;
    @FXML private Label heroCountLabel;
    @FXML private ListView<HeroItemViewModel> heroListView;
    @FXML private Label emptyLabel;
    @FXML private HBox errorBanner;
    @FXML private Label errorLabel;
    @FXML private Button reloginButton;
    @FXML private VBox loadingBox;

    private MainViewModel viewModel;

    @FXML
    private void initialize() {
        viewModel = AppContext.mainViewModel();

        playerNameLabel.textProperty().bind(viewModel.playerNameProperty());
        goldLabel.textProperty().bind(viewModel.goldProperty().asString());
        levelLabel.textProperty().bind(viewModel.levelProperty().asString());
        gemsLabel.textProperty().bind(viewModel.gemsProperty().asString());

        heroListView.setItems(viewModel.heroes());
        heroListView.setCellFactory(lv -> new HeroListCell());
        heroCountLabel.textProperty().bind(Bindings.size(viewModel.heroes()).asString("英雄（%d）"));

        // 空态
        emptyLabel.visibleProperty().bind(viewModel.emptyProperty());
        emptyLabel.managedProperty().bind(viewModel.emptyProperty());

        // 错误横幅 / 401 重新登录
        errorBanner.visibleProperty().bind(viewModel.errorMessageProperty().isNotEmpty());
        errorBanner.managedProperty().bind(errorBanner.visibleProperty());
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());
        reloginButton.visibleProperty().bind(viewModel.sessionExpiredProperty());
        reloginButton.managedProperty().bind(viewModel.sessionExpiredProperty());

        // Loading 遮罩
        loadingBox.visibleProperty().bind(viewModel.loadingProperty());
        loadingBox.managedProperty().bind(viewModel.loadingProperty());

        viewModel.load();
    }

    @FXML private void onRefresh() { viewModel.load(); }
    @FXML private void onMockGold() { viewModel.simulateGainGold(); }
    @FXML private void onMockLevel() { viewModel.simulateLevelUp(); }

    @FXML private void onLogout() { AppContext.logout(); Navigation.switchTo(FxmlView.LOGIN); }
    @FXML private void onRelogin() { AppContext.logout(); Navigation.switchTo(FxmlView.LOGIN); }

    @FXML private void goPool() { Navigation.switchTo(FxmlView.POOL); }
    @FXML private void goShop() { Navigation.switchTo(FxmlView.SHOP); }
    @FXML private void goBattle() { Navigation.switchTo(FxmlView.BATTLE); }
    @FXML private void goResult() { Navigation.switchTo(FxmlView.RESULT); }
    @FXML private void goMeta() { Navigation.switchTo(FxmlView.META); }
    @FXML private void goPve() { Navigation.switchTo(FxmlView.PVE); }
    @FXML private void goPvp() { Navigation.switchTo(FxmlView.PVP); }
    @FXML private void goLeaderboard() { Navigation.switchTo(FxmlView.LEADERBOARD); }
    @FXML private void goSettings() { Navigation.switchTo(FxmlView.SETTINGS); }
}