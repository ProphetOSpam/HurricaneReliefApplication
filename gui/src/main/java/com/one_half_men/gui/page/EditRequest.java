package com.one_half_men.gui.page;

import com.one_half_men.app.being.Being;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.request.Request;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.EditableListItem;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;

public class EditRequest extends VBox {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private final Request request;

    public EditRequest(Request request) {
        this.request = request;

        App.basicLoader(this, getClass().getResource("EditRequest.fxml"));
    }

    @FXML
    private TextArea description;

    @FXML
    private Button loc;

    @FXML
    private VBox peopleAndAnimals;

    @FXML
    private VBox aidRequested;

    @FXML
    private VBox externalParticipants;

    @FXML
    public void initialize() {
        description.setText(request.getDescription());
        loc.setText(request.getLocation().toText());
        {
            for (Being being : request.getBeings()) {
                EditableListItem item = new EditableListItem();

                item.setName(being.toText());

                peopleAndAnimals.getChildren().add(item);
            }
        }
        {
            for (Resource resource : request.getRequiredResources()) {
                EditableListItem item = new EditableListItem();

                item.setName(resource.toString());

                aidRequested.getChildren().add(item);
            }
            for (Specialty specialty : request.getRequiredSpecialties()) {
                EditableListItem item = new EditableListItem();

                item.setName(specialty.toString());

                aidRequested.getChildren().add(item);
            }
        }
        {
            for (Key<User> key : request.getParticipants()) {
                EditableListItem item = new EditableListItem();

                item.setName(APP.getUser(key).getPerson().getName());

                externalParticipants.getChildren().add(item);
            }
        }
    }

    @FXML
    public void onLocationPresed() {

    }

    private void save() {
        APP.createRequest(Request.builder()
                .description(description.getText())
                // TODO: not implement yet
                // .location()
                // .beings()
                // .requiredResources()
                // .requiredSpecialties()
                // .participants(participants)
                .build());
    }
}
