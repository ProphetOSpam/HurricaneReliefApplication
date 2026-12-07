package com.one_half_men.gui.page;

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
import com.one_half_men.gui.components.EditableListItem;
import com.one_half_men.gui.components.EditLocation;
import com.one_half_men.gui.components.EditScreen;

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

    private Location currentLocation;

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
    public void onLocationPressed() {
        EditLocation screen = new EditLocation(currentLocation) {
            @FXML
            public void onClose() {
                currentLocation = get();
                loc.setText(currentLocation.toText());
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

            // TODO: not implement yet
            // .location()
            // .beings()
            // .requiredResources()
            // .requiredSpecialties()
            // .participants(participants)
        });
    }
}
