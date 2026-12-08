package com.one_half_men.gui.components;

import com.one_half_men.app.being.Person;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.App;
import com.one_half_men.gui.Util;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class EditUser extends EditScreen<EditLocation.Modes> {
    public static final class UserMode implements Mode {
        private final VBox container = new VBox();
        private final Button swapToButton = new Button("Address");

        private final EditBeing editBeing = new EditBeing();
        private final EditLocation editLocation = new EditLocation();

        public UserMode(VBox parent) {
            editBeing.animalMode.disable();
            editBeing.personMode.enable();

            editBeing.load(null);
            editLocation.load(null);

            editBeing.title.setText("Person");
            Util.disableNode(editBeing.animalMode.swapToButton);
            Util.disableNode(editBeing.personMode.swapToButton);

            Util.disableNode(editBeing.close);
            Util.disableNode(editLocation.close);

            container.getChildren().addAll(editBeing, editLocation);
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

        public void load(User user) {
            editBeing.load(user.getPerson());
            editLocation.load(user.getLocation());
        }

        public void update(User user) {
            user.setPerson((Person) editBeing.get());
            user.setLocation(editLocation.get());
        }
    }

    protected final UserMode mode;

    private final User user;

    public EditUser(User user) {
        super();

        this.user = user;

        title.setText("User");

        mode = new UserMode(containerBox);
        mode.enable();
    }

    @FXML
    public void onClose() {
        mode.update(user);
        App.setRoot("page/Login");
    }
}
