package com.autochess.autochessclient.viewmodel;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class MainViewModel {

    private final StringProperty playerName = new SimpleStringProperty("测试玩家");
    private final IntegerProperty gold = new SimpleIntegerProperty(100);
    private final IntegerProperty level = new SimpleIntegerProperty(1);
    private final IntegerProperty gems = new SimpleIntegerProperty(10);

    public StringProperty playerNameProperty() {
        return playerName;
    }

    public IntegerProperty goldProperty() {
        return gold;
    }

    public IntegerProperty levelProperty() {
        return level;
    }

    public IntegerProperty gemsProperty() {
        return gems;
    }
}