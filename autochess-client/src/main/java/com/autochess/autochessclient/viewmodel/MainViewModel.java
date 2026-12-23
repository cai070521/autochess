package com.autochess.autochessclient.viewmodel;

import com.autochess.autochessclient.AppContext;
import com.autochess.autochessclient.model.ApiError;
import com.autochess.autochessclient.model.AuthSession;
import com.autochess.autochessclient.model.ErrorCode;
import com.autochess.autochessclient.model.PlayerAsset;
import com.autochess.autochessclient.service.MockCatalog;
import com.autochess.autochessclient.util.ErrorMessages;
import com.autochess.autochessclient.util.Fx;
import com.autochess.autochessclient.util.FxTaskRunner;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class MainViewModel {

    private final StringProperty playerName = new SimpleStringProperty("");
    private final IntegerProperty gold = new SimpleIntegerProperty(0);
    private final IntegerProperty level = new SimpleIntegerProperty(0);
    private final IntegerProperty gems = new SimpleIntegerProperty(0);

    private final BooleanProperty loading = new SimpleBooleanProperty(false);
    private final StringProperty errorMessage = new SimpleStringProperty("");
    private final BooleanProperty sessionExpired = new SimpleBooleanProperty(false);
    private final BooleanProperty empty = new SimpleBooleanProperty(false);

    private final ObservableList<HeroItemViewModel> heroes = FXCollections.observableArrayList();

    public MainViewModel() {
        AppContext.assets().subscribe(this::onAssetPushed);   // 订阅 Mock 推送
    }

    /** 进主界面时调一次 */
    public void load() {
        Fx.assertFxThread();
        if (loading.get()) return;

        AuthSession session = AppContext.session();
        if (session == null) {
            errorMessage.set("登录已失效，请重新登录");
            sessionExpired.set(true);
            return;
        }

        loading.set(true);
        errorMessage.set("");
        sessionExpired.set(false);

        FxTaskRunner.run(
                () -> AppContext.assets().fetch(session.token()),
                this::applyAsset,
                this::onLoadFailure);
    }

    /** 演示：后台线程冒充"服务端推来 +50 金币" */
    public void simulateGainGold() {
        Fx.assertFxThread();
        Thread t = new Thread(() -> AppContext.assets().mockGainGold(50), "mock-push-gold");
        t.setDaemon(true);
        t.start();
    }

    /** 演示：后台线程冒充"服务端推来升级" */
    public void simulateLevelUp() {
        Fx.assertFxThread();
        Thread t = new Thread(() -> AppContext.assets().mockLevelUp(), "mock-push-level");
        t.setDaemon(true);
        t.start();
    }

    private void applyAsset(PlayerAsset asset) {
        Fx.assertFxThread();
        loading.set(false);
        applyAssetFields(asset);
        refreshHeroes();
    }

    private void onLoadFailure(ApiError error) {
        Fx.assertFxThread();
        loading.set(false);
        errorMessage.set(ErrorMessages.toUserMessage(error));
        sessionExpired.set(error.code() == ErrorCode.UNAUTHORIZED);
    }

    /** 推送可能来自后台线程 → 必须切回 FX 线程再写 Property */
    private void onAssetPushed(PlayerAsset asset) {
        Fx.runLater(() -> {
            Fx.assertFxThread();
            applyAssetFields(asset);
        });
    }

    private void applyAssetFields(PlayerAsset asset) {
        playerName.set(asset.displayName());
        gold.set(asset.gold());
        level.set(asset.level());
        gems.set(asset.gems());
    }

    private void refreshHeroes() {
        boolean forceEmpty = AppContext.settings().simulateEmptyHeroes();
        List<HeroItemViewModel> items = forceEmpty
                ? List.of()
                : MockCatalog.heroes().stream().map(HeroItemViewModel::new).toList();
        heroes.setAll(items);
        empty.set(items.isEmpty());
    }

    public StringProperty playerNameProperty() { return playerName; }
    public IntegerProperty goldProperty() { return gold; }
    public IntegerProperty levelProperty() { return level; }
    public IntegerProperty gemsProperty() { return gems; }
    public BooleanProperty loadingProperty() { return loading; }
    public StringProperty errorMessageProperty() { return errorMessage; }
    public BooleanProperty sessionExpiredProperty() { return sessionExpired; }
    public BooleanProperty emptyProperty() { return empty; }
    public ObservableList<HeroItemViewModel> heroes() { return heroes; }
}