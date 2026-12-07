package com.one_half_men.gui.components;

import org.kordamp.ikonli.javafx.FontIcon;

import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import lombok.Getter;
import lombok.Setter;

public class ListItem<T> extends GridPane {
    public ListItem() {
        App.basicLoader(this, getClass().getResource("ListItem.fxml"));
    }

    public static <T> ListItem<T> editable() {
        return new ListItem<>();
    }

    public static <T> ListItem<T> deleteable() {
        ListItem<T> item = new ListItem<>();
        Util.disableNode(item.edit);
        return item;
    }

    public static <T> ListItem<T> immutable() {
        ListItem<T> item = new ListItem<>();
        Util.disableNode(item.edit);
        Util.disableNode(item.delete);
        return item;
    }

    @FXML
    protected Label name;

    @FXML
    protected FontIcon icon;

    @FXML
    protected MFXButton delete;

    @FXML
    protected MFXButton edit;

    protected @Getter @Setter T internal;

    public String getName() {
        return name.getText();
    }

    public void setName(String str) {
        name.setText(str);
    }

    public String getPromptText() {
        return name.getText();
    }

    @FXML
    public void onEdit() {
    }

    @FXML
    public void onDelete() {
    }
}
