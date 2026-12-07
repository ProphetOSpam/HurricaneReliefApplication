package com.one_half_men.gui.components;

import java.util.ArrayList;
import java.util.List;

import com.gluonhq.charm.glisten.control.DatePicker;
import com.one_half_men.app.being.Person;
import com.one_half_men.app.being.PhoneNumber;
import com.one_half_men.app.being.SpecialNeed;
import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.dialogs.MFXGenericDialog;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EditPerson extends MFXGenericDialog {
    @FXML
    private TextField firstName;

    @FXML
    private TextField lastName;

    @FXML 
    private TextField countryCode;

    @FXML 
    private TextField areaCode;

    @FXML 
    private TextField localNumber;

    @FXML
    private DatePicker dob;

    @FXML
    private VBox specialNeeds;

    public EditPerson() {
        App.basicLoader(this, getClass().getResource("EditPerson.fxml"));
    }

    public EditPerson(Person person) {
        this();

        load(person);
    }

    public void load(Person person) {
        firstName.setText(person.getFirstName());
        lastName.setText(person.getLastName());

        PhoneNumber phoneNumber = person.getPhoneNumber();
        countryCode.setText(phoneNumber.getCountryCode());
        areaCode.setText(phoneNumber.getAreaCode());
        localNumber.setText(phoneNumber.getLocalNumber());

        specialNeeds.getChildren().clear();
        List<SpecialNeed> needs = person.getSpecialNeeds();
        for (SpecialNeed need : needs) {
            HBox hbox = new HBox();

            TextField name = new TextField();
            name.setPromptText("Name");
            name.setText(need.getName());

            TextField description = new TextField();
            description.setPromptText("Description");
            description.setText(need.getDescription());

            hbox.getChildren().add(name);
            hbox.getChildren().add(description);

            specialNeeds.getChildren().add(hbox);
        }

        dob.setDate(person.getBirthDate());
    }

    public Person save() {
        List<SpecialNeed> needs = new ArrayList<>();

        for (HBox hbox : specialNeeds.getChildrenUnmodifiable().toArray(HBox[]::new)) {
            TextField name = (TextField) hbox.getChildrenUnmodifiable().get(0);
            TextField description = (TextField) hbox.getChildrenUnmodifiable().get(1);

            needs.add(new SpecialNeed(name.getText(), description.getText()));
        }

        return new Person(
                firstName.getText(),
                lastName.getText(),
                dob.getDate(),
                needs,
                new PhoneNumber(countryCode.getText(), areaCode.getText(), localNumber.getText()));
    }

    @FXML 
    public void onAddSpecialNeed() {
        HBox hbox = new HBox();

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField description = new TextField();
        description.setPromptText("Description");

        hbox.getChildren().add(name);
        hbox.getChildren().add(description);

        specialNeeds.getChildren().add(hbox);
    }
}
