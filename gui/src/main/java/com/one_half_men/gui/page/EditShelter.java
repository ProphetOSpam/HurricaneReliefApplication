package com.one_half_men.gui.page;

import java.awt.TextField;

import com.one_half_men.app.error.PermissionsError;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.shelter.Shelter;
import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;
import com.one_half_men.gui.components.EditLocation;
import com.one_half_men.gui.components.ListItem;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class EditShelter extends EditPage {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private final Shelter shelter;

    public EditShelter(Shelter request, boolean editable) {
        super(editable);

        this.shelter = request;

        App.basicLoader(this, getClass().getResource("EditRequest.fxml"));

        if (!editable) {
            Util.disableNode(newAid);
        } else {
            newAid.setOnAction(event -> makeListItemAid(null, aidSupplied));
        }
    }

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private TextField name;

    @FXML
    private VBox owners;

    @FXML
    private Button loc;
    private Location location;

    @FXML
    private VBox aidSupplied;

    @FXML
    protected Button newAid;

    @FXML
    public void initialize() {
        scrollPane.setFitToWidth(true);

        makeListItemBeing(APP.getUser(shelter.getOwner()).getPerson(), owners);

        loc.setText(shelter.getLocation().toText());

        for (Resource resource : shelter.getResources()) {
            makeListItemResource(resource, aidSupplied);
        }
    }

    @FXML
    public void onLocationPressed() {
        if (!editable)
            return;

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

    @SuppressWarnings("unchecked")
    @FXML
    private void save() throws PermissionsError {
        APP.editShelter(shelter, shelter -> {
            shelter.setName(name.getText());
            shelter.setLocation(location);
            shelter.getResources().clear();
            shelter.getResources().addAll(
                    aidSupplied.getChildren()
                            .stream()
                            .map(child -> ((ListItem<Resource>) child).getInternal())
                            .toList());
        });

        close();
    }

    @FXML
    private void close() {
        App.setRoot(new RequestsFeed());
    }
}
