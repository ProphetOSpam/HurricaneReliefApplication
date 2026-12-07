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
import com.one_half_men.gui.components.ListItem;
import com.one_half_men.gui.components.EditLocation;
import com.one_half_men.gui.components.EditBeing;

import javafx.fxml.FXML;
import javafx.stage.Popup;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

// Probably needs abstraction, as editShelter is very similar
public class EditRequest extends VBox {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private final Request request;

    private final Popup popup = new Popup();

    private void popup(Node node) {
        popup.getContent().add(node);

        popup.show(getScene().getWindow());
    }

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
                ListItem<Being> item = new ListItem<Being>(being, Being::toText) {
                    @Override
                    @FXML
                    public void onEdit() {
                        // This is stupid
                        ListItem<Being> item = this;
                        System.out.println(getInternal().toText());

                        popup(new EditBeing(getInternal()) {
                            @FXML
                            public void onClose() {
                                item.setInternal(get());
                                popup.getContent().removeFirst();
                                popup.hide();
                            }
                        });
                    }
                };

                peopleAndAnimals.getChildren().add(item);
            }
        }
        {
            for (Resource resource : request.getRequiredResources()) {
                ListItem<Resource> item = new ListItem<Resource>(resource, Resource::toText) {
                    @Override
                    @FXML
                    public void onEdit() {
                        // This is stupid
                        ListItem<Resource> item = this;
                        System.out.println(getInternal().toText());

                        // popup(new EditAid(getInternal()) {
                        // @FXML
                        // public void onClose() {
                        // item.setInternal(get());
                        // popup.getContent().removeFirst();
                        // popup.hide();
                        // }
                        // });
                    }
                };

                aidRequested.getChildren().add(item);
            }
            // for (Specialty specialty : request.getRequiredSpecialties()) {
            // ListItem<Specialty> item = ListItem.editable();
            //
            // aidRequested.getChildren().add(item);
            // }

        }
        {
            for (Key<User> key : request.getParticipants()) {
                User user = APP.getUser(key);
                ListItem<Key<User>> item = new ListItem<Key<User>>(key, u -> user.getUsername());

                item.makeDeleteOnly();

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

    @SuppressWarnings("unchecked")
    private void save() throws PermissionsError {
        APP.editRequest(request, request -> {
            request.setDescription(description.getText());
            request.setLocation(location);
            request.setRequiredResources(aidRequested.getChildren().stream().map(child -> {
                ListItem<Resource> item = (ListItem<Resource>) child;
                return item.getInternal();
            }).collect(Collectors.toSet()));
        });
    }
}
