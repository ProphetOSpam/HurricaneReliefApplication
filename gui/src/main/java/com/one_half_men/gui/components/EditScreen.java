package com.one_half_men.gui.components;

import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;

import io.github.palexdev.materialfx.dialogs.MFXGenericDialog;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public abstract class EditScreen<T extends EditScreen.Mode> extends MFXGenericDialog {
    public static interface Mode {
        public Node container();

        public Button swapToButton();

        public default void enable() {
            Util.enableNode(container());
            Util.disableNode(swapToButton());
        }

        public default void disable() {
            Util.disableNode(container());
            Util.enableNode(swapToButton());
        }
    }

    protected T[] modes;

    protected T mode;

    @FXML
    protected Label title;

    @FXML
    protected HBox buttonRow;

    @FXML
    protected VBox containerBox;

    @FXML
    protected Button close;

    @FXML
    protected Button save;

    protected void switchTo(T mode) {
        for (T m : modes) {
            m.disable();
        }

        mode.enable();

        this.mode = mode;
    }

    public EditScreen() {
        App.basicLoader(this, EditScreen.class.getResource("EditScreen.fxml"));
    }

    @FXML
    public void onClose() {
    }

    @FXML
    public void onSave() {
    }
}
