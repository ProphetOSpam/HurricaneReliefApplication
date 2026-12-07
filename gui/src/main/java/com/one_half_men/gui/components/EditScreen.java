package com.one_half_men.gui.components;

import java.util.Optional;

import com.one_half_men.app.location.Address;
import com.one_half_men.app.location.Coordinates;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.location.State;
import com.one_half_men.app.location.ZipCode;
import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;

import io.github.palexdev.materialfx.dialogs.MFXGenericDialog;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EditScreen extends MFXGenericDialog {
    public static abstract sealed class EditLocation {
        protected final Button swapToButton;

        public EditLocation(Button swapToButton) {
            this.swapToButton = swapToButton;
        }

        public void enable() {
            Util.enableNode(container());
            Util.disableNode(swapToButton);
        }

        public void disable() {
            Util.disableNode(container());
            Util.enableNode(swapToButton);
        }

        public abstract Location get();

        public abstract Node container();

        public static final class EditAddress extends EditLocation {
            private final VBox container = new VBox();

            private final TextField streetAddress = new TextField();
            private final TextField city = new TextField();
            private final TextField state = new TextField();
            private final TextField zipCode = new TextField();

            public EditAddress(VBox parent) {
                super(new Button("Address"));

                streetAddress.setPromptText("Street Address");
                city.setPromptText("City");
                state.setPromptText("State");
                zipCode.setPromptText("Zip Code");

                container.getChildren().addAll(streetAddress, city, state, zipCode);
                parent.getChildren().add(container);

                disable();
            }

            public void load(Address address) {
                streetAddress.setText(address.getStreetAddress());
                city.setText(address.getCity());
                state.setText(address.getState().getAbbreviation());
                zipCode.setText(
                        address.getZipCode().isPresent()
                                ? address.getZipCode().get().getValue()
                                : "");
            }

            @Override
            public Location get() {
                Optional<State> s = State.fromAbbreviation(state.getText());
                return new Address(
                        streetAddress.getText(),
                        city.getText(),
                        s.isPresent() ? s.get() : null,
                        Optional.of(new ZipCode(zipCode.getText())));
            }

            @Override
            public Node container() {
                return container;
            }
        }

        public static final class EditCoordinates extends EditLocation {
            private final VBox container = new VBox();

            private final TextField latitude = new TextField();
            private final TextField longitude = new TextField();

            public EditCoordinates(VBox parent) {
                super(new Button("Coordinates"));

                latitude.setPromptText("Latitude");
                longitude.setPromptText("Longitude");

                container.getChildren().addAll(latitude, longitude);
                parent.getChildren().add(container);

                disable();
            }

            public void load(Coordinates coordinates) {
                latitude.setText(String.valueOf(coordinates.getLatitude()));
                longitude.setText(String.valueOf(coordinates.getLongitude()));
            }

            @Override
            public Location get() {
                return new Coordinates(
                        Double.valueOf(latitude.getText()),
                        Double.valueOf(longitude.getText()));
            }

            @Override
            public Node container() {
                return container;
            }
        }
    }

    private final EditLocation.EditAddress editAddress;

    private final EditLocation.EditCoordinates editCoordinates;

    private final EditLocation[] modes;

    private EditLocation mode;

    @FXML
    public Label title;

    @FXML
    private HBox buttonRow;

    @FXML
    private VBox containerBox;

    @FXML
    private Button close;

    private void switchTo(EditLocation editLocation) {
        for (EditLocation m : modes) {
            m.disable();
        }

        editLocation.enable();

        mode = editLocation;
    }

    public EditScreen(Location location) {
        App.basicLoader(this, EditScreen.class.getResource("EditScreen.fxml"));

        editAddress = new EditLocation.EditAddress(containerBox);
        editAddress.swapToButton.setOnAction(event -> switchTo(editAddress));

        editCoordinates = new EditLocation.EditCoordinates(containerBox);
        editCoordinates.swapToButton.setOnAction(event -> switchTo(editCoordinates));

        modes = new EditLocation[] { editAddress, editCoordinates };

        for (var m : modes) {
            buttonRow.getChildren().add(m.swapToButton);
            m.disable();
        }

        switch (location) {
            case Coordinates coordinates -> {
                editCoordinates.load(coordinates);
                switchTo(editCoordinates);
            }

            case Address address -> {
                editAddress.load(address);
                switchTo(editAddress);
            }

            case null, default -> {
                switchTo(editCoordinates);
            }
        }
    }

    public Location getLocation() {
        return mode.get();
    }

    @FXML
    public void onClose() {
    }
}
