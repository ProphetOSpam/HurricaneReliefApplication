package com.one_half_men.gui.components;

import static com.one_half_men.gui.Util.disableNode;
import static com.one_half_men.gui.Util.enableNode;

import java.net.URL;
import java.util.Optional;

import com.one_half_men.app.location.Address;
import com.one_half_men.app.location.Coordinates;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.location.State;
import com.one_half_men.app.location.ZipCode;
import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.dialogs.MFXGenericDialog;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class EditLocation extends MFXGenericDialog {
    protected static URL loadLocation = EditLocation.class.getResource("EditLocation.fxml");

    @FXML
    private Button coordinatesButton;
    @FXML
    private Button addressButton;

    @FXML
    private VBox coordinateFields;
    @FXML
    private TextField latitude;
    @FXML
    private TextField longitude;

    @FXML
    private VBox addressFields;
    @FXML
    private TextField streetAddress;
    @FXML
    private TextField city;
    @FXML
    private TextField state;
    @FXML
    private TextField zipCode;

    @FXML
    private Button close;

    private void switchToAddress() {
        enableNode(coordinatesButton);
        enableNode(addressFields);
        disableNode(addressButton);
        disableNode(coordinateFields);
    }

    private void switchToCoordinates() {
        enableNode(addressButton);
        enableNode(coordinateFields);
        disableNode(coordinatesButton);
        disableNode(addressFields);
    }

    private boolean isAddress() {
        return addressFields.isVisible();
    }

    public EditLocation(Location location) {
        App.basicLoader(this, loadLocation);

        switch (location) {
            case Coordinates coordinates -> {
                loadCoordinates(coordinates);
                switchToCoordinates();
            }
            case Address address -> {
                loadAddress(address);
                switchToAddress();
            }
            case null, default -> {
                switchToCoordinates();
            }
        }
    }

    @FXML
    public void onCoordinatesPressed() {
        switchToCoordinates();
    }

    @FXML
    public void onAddressPressed() {
        switchToAddress();
    }

    public void loadCoordinates(Coordinates coordinates) {
        latitude.setText(String.valueOf(coordinates.getLatitude()));
        longitude.setText(String.valueOf(coordinates.getLongitude()));
    }

    public void loadAddress(Address address) {
        streetAddress.setText(address.getStreetAddress());
        city.setText(address.getCity());
        state.setText(address.getState().getAbbreviation());

        zipCode.setText(
                address.getZipCode().isPresent()
                        ? address.getZipCode().get().getValue()
                        : "");
    }

    public Location getLocation() {
        if (isAddress()) {
            Optional<State> s = State.fromAbbreviation(state.getText());
            return new Address(streetAddress.getText(), city.getText(), s.isPresent() ? s.get() : null,
                    Optional.of(new ZipCode(zipCode.getText())));
        } else {
            return new Coordinates(Double.valueOf(latitude.getText()), Double.valueOf(longitude.getText()));
        }
    }

    @FXML
    public void onClose() {
    }
}
