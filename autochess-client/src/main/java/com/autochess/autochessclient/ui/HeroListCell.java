package com.autochess.autochessclient.ui;

import com.autochess.autochessclient.viewmodel.HeroItemViewModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

/** 列表里的一行怎么画。cell 会被复用，所以每次先 unbind 再 bind，避免串数据。 */
public class HeroListCell extends ListCell<HeroItemViewModel> {

    private final Label nameLabel = new Label();
    private final Label metaLabel = new Label();
    private final Label skillLabel = new Label();
    private final VBox root = new VBox(2, nameLabel, metaLabel, skillLabel);
    private final Tooltip tooltip = new Tooltip();

    public HeroListCell() {
        nameLabel.getStyleClass().add("hero-name");
        metaLabel.getStyleClass().add("hero-meta");
        skillLabel.getStyleClass().add("hero-skill");
        skillLabel.setWrapText(true);
        root.getStyleClass().add("hero-card");
        setPrefWidth(0); // 防止出现横向滚动条
    }

    @Override
    protected void updateItem(HeroItemViewModel item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
            setTooltip(null);
            return;
        }

        nameLabel.textProperty().unbind();
        metaLabel.textProperty().unbind();
        skillLabel.textProperty().unbind();
        tooltip.textProperty().unbind();

        nameLabel.textProperty().bind(item.nameProperty());
        metaLabel.textProperty().bind(item.metaProperty());
        skillLabel.textProperty().bind(item.skillSummaryProperty());
        tooltip.textProperty().bind(item.skillTooltipProperty());

        setGraphic(root);
        setTooltip(tooltip);
    }
}