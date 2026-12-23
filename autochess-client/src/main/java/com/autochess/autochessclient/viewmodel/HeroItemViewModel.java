package com.autochess.autochessclient.viewmodel;

import com.autochess.autochessclient.model.HeroSummary;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** 英雄列表的一行：名称/职业/技能摘要都是可绑定属性。 */
public class HeroItemViewModel {

    private final StringProperty heroId = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty theme = new SimpleStringProperty();
    private final StringProperty heroClass = new SimpleStringProperty();
    private final IntegerProperty star = new SimpleIntegerProperty(1);
    private final IntegerProperty energyMax = new SimpleIntegerProperty(100);
    private final StringProperty activeSkill = new SimpleStringProperty();
    private final StringProperty passiveSkill = new SimpleStringProperty();
    private final StringProperty skillSummary = new SimpleStringProperty();

    private final StringBinding meta;          // "三国 · 刺客 · 1★"
    private final StringBinding skillTooltip;  // "主动：…\n被动：…"

    public HeroItemViewModel(HeroSummary h) {
        heroId.set(h.heroId());
        name.set(h.name());
        theme.set(h.theme());
        heroClass.set(h.heroClass());
        star.set(h.star());
        energyMax.set(h.energyMax());
        activeSkill.set(h.activeSkill());
        passiveSkill.set(h.passiveSkill());
        skillSummary.set(h.skillSummary());

        this.meta = Bindings.createStringBinding(
                () -> theme.get() + " · " + heroClass.get() + " · " + star.get() + "★",
                theme, heroClass, star);
        this.skillTooltip = Bindings.createStringBinding(
                () -> "主动：" + activeSkill.get() + "\n被动：" + passiveSkill.get(),
                activeSkill, passiveSkill);
    }

    public StringProperty heroIdProperty() { return heroId; }
    public StringProperty nameProperty() { return name; }
    public StringProperty themeProperty() { return theme; }
    public StringProperty heroClassProperty() { return heroClass; }
    public IntegerProperty starProperty() { return star; }
    public IntegerProperty energyMaxProperty() { return energyMax; }
    public StringProperty activeSkillProperty() { return activeSkill; }
    public StringProperty passiveSkillProperty() { return passiveSkill; }
    public StringProperty skillSummaryProperty() { return skillSummary; }
    public StringBinding metaProperty() { return meta; }
    public StringBinding skillTooltipProperty() { return skillTooltip; }
}