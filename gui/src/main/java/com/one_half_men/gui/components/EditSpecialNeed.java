package com.one_half_men.gui.components;

import java.util.ArrayList;
import java.util.List;

import com.gluonhq.charm.glisten.control.DatePicker;
import com.one_half_men.app.being.Person;
import com.one_half_men.app.being.PhoneNumber;
import com.one_half_men.app.being.SpecialNeed;
import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.dialogs.MFXGenericDialog;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EditSpecialNeed extends MFXGenericDialog {
    @FXML
    private TextField name;

    @FXML
    private TextField description;

    public EditSpecialNeed() {
        App.basicLoader(this, getClass().getResource("EditPerson.fxml"));
    }

    public EditSpecialNeed(SpecialNeed specialNeed) {
        this();

        load(specialNeed);
    }

    public void load(SpecialNeed need) {
        name.setText(need.getName());
        description.setText(need.getDescription());
    }

	public SpecialNeed save() {
        return new SpecialNeed(
                name.getText(),
                description.getText());
    }
}
