package com.one_half_men.gui.components;

import com.one_half_men.app.being.Animal;
import com.one_half_men.app.being.Being;
import com.one_half_men.app.being.Person;
import com.one_half_men.app.being.PhoneNumber;
import com.one_half_men.app.being.SpecialNeed;
import com.one_half_men.app.being.Species;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EditBeing extends EditScreen<EditBeing.Modes> {
    public static class SpecialNeedsBox extends HBox {
        public final TextField name = new TextField();
        public final TextField description = new TextField();

        public SpecialNeedsBox() {
            name.setPromptText("Name");
            description.setPromptText("Description");

            getChildren().addAll(name, description);
        }

        public void load(SpecialNeed need) {
            name.setText(need.getName());
            description.setText(need.getDescription());
        }

        public SpecialNeed get() {
            return new SpecialNeed(name.getText(), description.getText());
        }
    }

    public static abstract sealed interface Modes extends Mode {
        public Being get();

        public static sealed abstract class BeingMode implements Modes {
            protected final VBox container = new VBox();
            protected final Button swapToButton = new Button("Being");

            protected final TextField firstName = new TextField();
            protected final TextField lastName = new TextField();

            protected final DatePicker dob = new DatePicker();
            protected final VBox specialNeeds = new VBox();

            public BeingMode(VBox parent) {
                firstName.setPromptText("First Name");
                lastName.setPromptText("Last Name");

                dob.setPromptText("MM/DD/YYYY");
                dob.setPrefWidth(Double.POSITIVE_INFINITY);

                container.getChildren().addAll(
                        firstName,
                        lastName,
                        dob,
                        specialNeeds);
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

            public void load(Being being) {
                firstName.setText(being.getFirstName());
                lastName.setText(being.getLastName());

                dob.setValue(being.getBirthDate());

                specialNeeds.getChildren().clear();
                for (SpecialNeed need : being.getSpecialNeeds()) {
                    var box = new SpecialNeedsBox();
                    box.load(need);
                    specialNeeds.getChildren().add(box);
                }
            }

            @Override
            public Being get() {
                throw new UnsupportedOperationException();
            }
        }

        public static final class AnimalMode extends BeingMode {
            protected final TextField species = new TextField();

            public AnimalMode(VBox parent) {
                super(parent);

                swapToButton.setText("Animal");

                species.setPromptText("Species");

                container.getChildren().addAll(species);
            }

            @Override
            public void load(Being being) {
                throw new UnsupportedOperationException();
            }

            public void load(Animal animal) {
                super.load(animal);

                species.setText(animal.getSpecies().getValue());
            }

            @Override
            public Animal get() {
                return new Animal(
                        firstName.getText(),
                        lastName.getText(),
                        dob.getValue(),
                        specialNeeds.getChildrenUnmodifiable()
                                .stream()
                                .map(need -> ((SpecialNeedsBox) need).get())
                                .toList(),
                        new Species(species.getText()));
            }
        }

        public static final class PersonMode extends BeingMode {
            protected final TextField countryCode = new TextField();
            protected final TextField areaCode = new TextField();
            protected final TextField localNumber = new TextField();

            public PersonMode(VBox parent) {
                super(parent);

                swapToButton.setText("Person");

                countryCode.setPromptText("Country Code (+1)");
                areaCode.setPromptText("Area Code (123)");
                localNumber.setPromptText("Area Code (456-7890)");

                container.getChildren().addAll(
                        countryCode,
                        areaCode,
                        localNumber);
            }

            @Override
            public void load(Being being) {
                throw new UnsupportedOperationException();
            }

            public void load(Person person) {
                super.load(person);

                countryCode.setText(person.getPhoneNumber().getCountryCode());
                areaCode.setText(person.getPhoneNumber().getAreaCode());
                localNumber.setText(person.getPhoneNumber().getLocalNumber());
            }

            @Override
            public Person get() {
                return new Person(
                        firstName.getText(),
                        lastName.getText(),
                        dob.getValue(),
                        specialNeeds.getChildrenUnmodifiable()
                                .stream()
                                .map(need -> ((SpecialNeedsBox) need).get())
                                .toList(),
                        new PhoneNumber(
                                countryCode.getText(),
                                areaCode.getText(),
                                localNumber.getText()));
            }
        }
    }

    protected final Modes.AnimalMode animalMode;

    protected final Modes.PersonMode personMode;

    public EditBeing() {
        super();

        title.setText("Being");

        animalMode = new Modes.AnimalMode(containerBox);
        animalMode.swapToButton.setOnAction(event -> switchTo(animalMode));

        personMode = new Modes.PersonMode(containerBox);
        personMode.swapToButton.setOnAction(event -> switchTo(personMode));

        modes = new Modes[] { animalMode, personMode };

        for (var m : modes) {
            buttonRow.getChildren().add(m.swapToButton());
            m.disable();
        }
    }

    public EditBeing(Being being) {
        this();

        load(being);
    }

    public void load(Being being) {
        switch (being) {
            case Animal animal -> {
                animalMode.load(animal);
                switchTo(animalMode);
            }

            case Person person -> {
                personMode.load(person);
                switchTo(personMode);
            }

            case null, default -> {
                switchTo(personMode);
            }
        }
    }

    public Being get() {
        return mode.get();
    }
}
