package com.one_half_men.gui.components;

import java.util.Optional;

import com.one_half_men.app.location.Address;
import com.one_half_men.app.location.Coordinates;
import com.one_half_men.app.location.Location;
import com.one_half_men.app.location.State;
import com.one_half_men.app.location.ZipCode;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class EditLocation extends EditScreen<EditLocation.Modes> {
    public static abstract sealed interface Modes extends Mode {
        public Location get();

        public static final class AddressMode implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Address");

            private final TextField streetAddress = new TextField();
            private final TextField city = new TextField();
            private final TextField state = new TextField();
            private final TextField zipCode = new TextField();

            public AddressMode(VBox parent) {
                streetAddress.setPromptText("Street Address");
                city.setPromptText("City");
                state.setPromptText("State");
                zipCode.setPromptText("Zip Code");

                container.getChildren().addAll(streetAddress, city, state, zipCode);
                parent.getChildren().add(container);

                disable();
            }

            @Override
            public Node container() {
                return container;
            }

            @Override
            public Button swapToButton() {
                return swapToButton;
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
        }

        public static final class CoordinatesMode implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Coordinates");

            private final TextField latitude = new TextField();
            private final TextField longitude = new TextField();

            public CoordinatesMode(VBox parent) {
                latitude.setPromptText("Latitude");
                longitude.setPromptText("Longitude");

                container.getChildren().addAll(latitude, longitude);
                parent.getChildren().add(container);

                disable();
            }

            @Override
            public Node container() {
                return container;
            }

            @Override
            public Button swapToButton() {
                return swapToButton;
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
        }
    }

    private final Modes.AddressMode addressMode;

    private final Modes.CoordinatesMode coordinatesMode;

    public EditLocation() {
        super();

        title.setText("Location");

        addressMode = new Modes.AddressMode(containerBox);
        addressMode.swapToButton.setOnAction(event -> switchTo(addressMode));

        coordinatesMode = new Modes.CoordinatesMode(containerBox);
        coordinatesMode.swapToButton.setOnAction(event -> switchTo(coordinatesMode));

        modes = new Modes[] { addressMode, coordinatesMode };

        for (var m : modes) {
            buttonRow.getChildren().add(m.swapToButton());
            m.disable();
        }
    }

    public EditLocation(Location location) {
        this();

        load(location);
    }

    public void load(Location location) {
        switch (location) {
            case Coordinates coordinates -> {
                coordinatesMode.load(coordinates);
                switchTo(coordinatesMode);
            }

            case Address address -> {
                addressMode.load(address);
                switchTo(addressMode);
            }

            case null, default -> {
                switchTo(coordinatesMode);
            }
        }
    }

    public Location get() {
        return mode.get();
    }
}
