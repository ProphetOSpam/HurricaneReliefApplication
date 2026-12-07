package com.one_half_men.gui.page;

import java.util.Set;

import com.one_half_men.app.being.Being;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.error.PermissionsError;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.request.Request;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.ListItem;
import com.one_half_men.gui.components.EditLocation;

import javafx.fxml.FXML;
import javafx.stage.Popup;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

public class EditRequest extends VBox {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private final Request request;

    private final Popup popup = new Popup();

    public EditRequest(Request request) {
        this.request = request;
        popup.setX(0);
        popup.setY(0);

        App.basicLoader(this, getClass().getResource("EditRequest.fxml"));
    }

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private TextArea description;

    @FXML
    private Button loc;
    private Location location;

    @FXML
    private VBox peopleAndAnimals;

    @FXML
    private VBox aidRequested;

    @FXML
    private VBox externalParticipants;

    @FXML
    public void initialize() {
        scrollPane.setFitToWidth(true);

        description.setText(request.getDescription());
        loc.setText(request.getLocation().toText());
        {
            for (Being being : request.getBeings()) {
                ListItem<Being> item = ListItem.editable();

                item.setName(being.toText());

                peopleAndAnimals.getChildren().add(item);
            }
        }
        {
            for (Resource resource : request.getRequiredResources()) {
                ListItem<Resource> item = ListItem.editable();

                item.setName(resource.toString());

                aidRequested.getChildren().add(item);
            }
            for (Specialty specialty : request.getRequiredSpecialties()) {
                ListItem<Specialty> item = ListItem.editable();

                item.setName(specialty.toString());

                aidRequested.getChildren().add(item);
            }
        }
        {
            for (Key<User> key : request.getParticipants()) {
                ListItem<Key<User>> item = ListItem.deleteable();

                item.setName(APP.getUser(key).getUsername());

                externalParticipants.getChildren().add(item);
            }
        }
    }

    @FXML
    public void onLocationPressed() {
        EditLocation screen = new EditLocation(location) {
            @FXML
            public void onClose() {
                location = get();
                loc.setText(location.toText());
                popup.getContent().removeFirst();
                popup.hide();
            }
        };

        popup.getContent().add(screen);

        popup.show(getScene().getWindow());
    }

    @FXML
    public void newBeing() {
    }

    @FXML
    public void newAid() {
    }

    private void save() throws PermissionsError {
        APP.editRequest(request, request -> {
            request.setDescription(description.getText());
            request.setLocation(location);
            request.setRequiredResources(Set.of());
            request.setRequiredSpecialties(Set.of());

            // TODO: not implement yet
            // .location()
            // .beings()
            // .requiredResources()
            // .requiredSpecialties()
            // .participants(participants)
        });
    }
}
