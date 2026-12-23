package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.nav.FxmlView;
import com.autochess.autochessclient.nav.Navigation;
import com.autochess.autochessclient.viewmodel.MainViewModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    private final MainViewModel viewModel = new MainViewModel();

    @FXML
    private Label playerNameLabel;

    @FXML
    private Label goldLabel;

    @FXML
    private Label levelLabel;

    @FXML
    private Label gemsLabel;

    @FXML
    private void initialize() {
        playerNameLabel.textProperty().bind(viewModel.playerNameProperty());
        goldLabel.textProperty().bind(viewModel.goldProperty().asString());
        levelLabel.textProperty().bind(viewModel.levelProperty().asString());
        gemsLabel.textProperty().bind(viewModel.gemsProperty().asString());
    }

    @FXML private void goPool() { Navigation.switchTo(FxmlView.POOL); }
    @FXML private void goShop() { Navigation.switchTo(FxmlView.SHOP); }
    @FXML private void goBattle() { Navigation.switchTo(FxmlView.BATTLE); }
    @FXML private void goResult() { Navigation.switchTo(FxmlView.RESULT); }
    @FXML private void goMeta() { Navigation.switchTo(FxmlView.META); }
    @FXML private void goPve() { Navigation.switchTo(FxmlView.PVE); }
    @FXML private void goPvp() { Navigation.switchTo(FxmlView.PVP); }
    @FXML private void goLeaderboard() { Navigation.switchTo(FxmlView.LEADERBOARD); }
    @FXML private void goSettings() { Navigation.switchTo(FxmlView.SETTINGS); }

    @FXML
    private void logout() {
        Navigation.switchTo(FxmlView.LOGIN);
    }
}