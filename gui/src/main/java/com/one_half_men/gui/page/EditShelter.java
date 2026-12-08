package com.one_half_men.gui.page;

import com.one_half_men.app.db.Key;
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
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class EditShelter extends EditPage {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    private final Key<Shelter> shelterKey;
    private final Shelter shelter;

    public EditShelter(Key<Shelter> key, boolean editable) {
        super(editable);

        this.shelterKey = key;
        this.shelter = APP.getShelter(key);

        App.basicLoader(this, getClass().getResource("EditShelter.fxml"));

        if (!editable) {
            Util.disableNode(newAid);
        } else {
            newAid.setOnAction(event -> makeListItemResource(null, aidSupplied));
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

        var item = makeListItemBeing(APP.getUser(shelter.getOwner()).getPerson(), owners);
        item.makeImmutable();

        if (shelter.getLocation() != null) {
            loc.setText(shelter.getLocation().toText());
            location = shelter.getLocation();
        }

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
        App.setRoot(new SheltersFeed());
    }
}
