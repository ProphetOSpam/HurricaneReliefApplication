package com.one_half_men.gui.components;

import java.util.function.Function;

import org.kordamp.ikonli.javafx.FontIcon;

import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import lombok.Getter;

public class ListItem<T> extends GridPane {
    private Function<T, String> toString;

    public ListItem(Function<T, String> toString) {
        this.toString = toString;

        App.basicLoader(this, ListItem.class.getResource("ListItem.fxml"));
    }

    public ListItem(T internal, Function<T, String> toString) {
        this(toString);
        setInternal(internal);
    }

    public void makeDeleteOnly() {
        Util.disableNode(edit);
    }

    public void makeImmutable() {
        Util.disableNode(edit);
        Util.disableNode(delete);
    }

    @FXML
    protected Label name;

    @FXML
    protected FontIcon icon;

    @FXML
    protected MFXButton delete;

    @FXML
    protected MFXButton edit;

    protected @Getter T internal;

    public void setInternal(T internal) {
        this.internal = internal;
        name.setText(internal != null ? toString.apply(internal) : "");
    }

    @FXML
    public void onEdit() {
    }

    @FXML
    public void onDelete() {
    }
}
