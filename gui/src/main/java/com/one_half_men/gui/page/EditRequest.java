package com.one_half_men.gui.page;

import java.util.stream.Collectors;

import com.one_half_men.app.being.Being;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.error.PermissionsError;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.request.Request;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;
import com.one_half_men.gui.components.EditLocation;
import com.one_half_men.gui.components.ListItem;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

// Probably needs abstraction, as editShelter is very similar
public class EditRequest extends EditPage {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private Key<Request> requestKey;
    private Request request;

    @FXML
    protected Button participate;

    @FXML
    protected Button close;

    @FXML
    protected Button save;

    @FXML
    protected Button newAid;

    @FXML
    protected Button newBeing;

    public EditRequest(Key<Request> requestKey, boolean editable) {
        super(editable);

        this.requestKey = requestKey;
        this.request = APP.getRequest(requestKey);

        App.basicLoader(this, getClass().getResource("EditRequest.fxml"));

        if (!editable) {
            Util.disableNode(newAid);
            Util.disableNode(newBeing);
            Util.disableNode(save);

            GridPane.setColumnSpan(close, 2);

            Key<User> key = APP.getLoggedInUserKey().get();
            var participants = request.getParticipants();

            participate.setText(participants.contains(key) ? "Unparticipate" : "Participate");

            participate.setOnAction(event -> {
                if (participants.contains(key)) {
                    for (Node node : externalParticipants.getChildren()) {
                        @SuppressWarnings("unchecked")
                        var item = (ListItem<Key<User>>) node;
                        if (item.getInternal().equals(key)) {
                            externalParticipants.getChildren().remove(node);
                            participants.remove(key);
                            participate.setText("Participate");
                            break;
                        }
                    }
                } else {
                    participants.add(key);
                    makeListItemUser(key, externalParticipants);
                    participate.setText("Unparticipate");
                }
            });
        } else {
            newAid.setOnAction(event -> makeListItemResource(null, aidRequested));
            newBeing.setOnAction(event -> makeListItemBeing(null, peopleAndAnimals));
            Util.disableNode(participate);
        }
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

        if (request.getDescription() != null) {
            description.setText(request.getDescription());
        }

        if (request.getLocation() != null) {
            loc.setText(request.getLocation().toText());
            location = request.getLocation();
        }

        for (Being being : request.getBeings()) {
            makeListItemBeing(being, peopleAndAnimals);
        }

        for (Resource resource : request.getRequiredResources()) {
            makeListItemResource(resource, aidRequested);
        }

        for (Key<User> key : request.getParticipants()) {
            makeListItemUser(key, externalParticipants);
        }
    }

    @FXML
    public void onLocationPressed() {
        if (!editable)
            return;

        EditLocation screen = new EditLocation(location) {
            @FXML
            public void onSave() {
                location = get();
                loc.setText(location.toText());
                onClose();
            }

            @FXML
            public void onClose() {
                popup.getContent().removeFirst();
                popup.hide();
            }
        };

        popup.getContent().add(screen);

        popup.show(getScene().getWindow());
    }

    @SuppressWarnings("unchecked")
    @FXML
    private void onSave() throws PermissionsError {
        request.setDescription(description.getText());
        request.setLocation(location);
        request.setRequiredResources(aidRequested.getChildren().stream().map(child -> {
            ListItem<Resource> item = (ListItem<Resource>) child;
            return item.getInternal();
        }).collect(Collectors.toSet()));

        onClose();
    }

    @FXML
    private void onClose() {
        App.setRoot(new RequestsFeed());
    }
}
