package com.one_half_men.gui.components;

import org.kordamp.ikonli.javafx.FontIcon;

import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import lombok.Getter;
import lombok.Setter;

public class EditableListItem<T> extends HBox {
    public EditableListItem() {
        App.basicLoader(this, getClass().getResource("EditableListItem.fxml"));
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
    public void onEdit(ActionEvent event) {
    }

    @FXML
    public void onDelete(ActionEvent event) {
    }
}
