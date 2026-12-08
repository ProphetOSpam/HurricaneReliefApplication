package com.one_half_men.gui.components;

import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.shelter.Resource.AnimalCapacity;
import com.one_half_men.app.shelter.Resource.HumanCapacity;
import com.one_half_men.app.shelter.Resource.MedicalStaff;
import com.one_half_men.app.shelter.Resource.WheelchairAccessible;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class EditAid extends EditScreen<EditAid.Modes> {
    public static abstract sealed interface Modes extends EditScreen.Mode {
        public Resource get();

        public static final class HumanCapacity implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Human Capacity");

            private final TextField max = new TextField();
            private final TextField current = new TextField();

            public HumanCapacity(VBox parent) {
                max.setPromptText("Max");
                current.setPromptText("Current");

                container.getChildren().addAll(max, current);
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

            public void load(Resource.HumanCapacity humanCapacity) {
                max.setText(String.valueOf(humanCapacity.getMax()));
                current.setText(String.valueOf(humanCapacity.getCurrent()));
            }

            @Override
            public Resource.HumanCapacity get() {
                return new Resource.HumanCapacity(Integer.valueOf(max.getText()), Integer.valueOf(current.getText()));
            }
        }

        public static final class AnimalCapacity implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Animal Capacity");

            private final TextField max = new TextField();
            private final TextField current = new TextField();

            public AnimalCapacity(VBox parent) {
                max.setPromptText("Max");
                current.setPromptText("Current");

                container.getChildren().addAll(max, current);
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

            public void load(Resource.AnimalCapacity animalCapacity) {
                max.setText(String.valueOf(animalCapacity.getMax()));
                current.setText(String.valueOf(animalCapacity.getCurrent()));
            }

            @Override
            public Resource.AnimalCapacity get() {
                return new Resource.AnimalCapacity(Integer.valueOf(max.getText()), Integer.valueOf(current.getText()));
            }
        }

        public static final class MedicalStaff implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Medical Staff");

            @Override
            public Node container() {
                return container;
            }

            @Override
            public Button swapToButton() {
                return swapToButton;
            }

            @Override
            public Resource get() {
                return new Resource.MedicalStaff();
            }
        }

        public static final class WheelchairAccessible implements Modes {
            private final VBox container = new VBox();
            private final Button swapToButton = new Button("Wheelchair Accessible");

            @Override
            public Node container() {
                return container;
            }

            @Override
            public Button swapToButton() {
                return swapToButton;
            }

            @Override
            public Resource get() {
                return new Resource.MedicalStaff();
            }
        }
    }

    private final Modes.HumanCapacity humanCapacityMode;
    private final Modes.AnimalCapacity animalCapacityMode;
    private final Modes.MedicalStaff medicalStaffMode;
    private final Modes.WheelchairAccessible wheelchairAccessibleMode;

    public EditAid(Resource resource) {
        super();

        title.setText("Edit Aid");

        humanCapacityMode = new Modes.HumanCapacity(containerBox);
        humanCapacityMode.swapToButton.setOnAction(event -> switchTo(humanCapacityMode));

        animalCapacityMode = new Modes.AnimalCapacity(containerBox);
        animalCapacityMode.swapToButton.setOnAction(event -> switchTo(animalCapacityMode));

        medicalStaffMode = new Modes.MedicalStaff();
        medicalStaffMode.swapToButton.setOnAction(event -> switchTo(medicalStaffMode));

        wheelchairAccessibleMode = new Modes.WheelchairAccessible();
        wheelchairAccessibleMode.swapToButton.setOnAction(event -> switchTo(wheelchairAccessibleMode));

        modes = new Modes[] { humanCapacityMode, animalCapacityMode, medicalStaffMode, wheelchairAccessibleMode };

        for (var m : modes) {
            buttonRow.getChildren().add(m.swapToButton());
            m.disable();
        }

        switch (resource) {
            case HumanCapacity humanCapacity -> {
                humanCapacityMode.load(humanCapacity);
                switchTo(humanCapacityMode);
            }

            case AnimalCapacity animalCapacity -> {
                animalCapacityMode.load(animalCapacity);
                switchTo(animalCapacityMode);
            }

            case MedicalStaff medicalStaff -> {
                switchTo(medicalStaffMode);
            }

            case WheelchairAccessible wheelchairAccessible -> {
                switchTo(wheelchairAccessibleMode);
            }

            case null, default -> {
                switchTo(humanCapacityMode);
            }
        }
    }

    public Resource get() {
        return mode.get();
    }
}
