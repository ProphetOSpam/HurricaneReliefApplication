package com.one_half_men.gui.page;

import com.one_half_men.app.being.Being;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.components.ListItem;
import com.one_half_men.gui.components.EditBeing;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

public abstract class EditPage extends VBox {
    protected static final HurricaneApplication APP = HurricaneApplication.getInstance();

    protected final Popup popup = new Popup();

    protected void popup(Node node) {
        popup.getContent().add(node);

        popup.show(getScene().getWindow());
    }

    public EditPage() {
        popup.setX(0);
        popup.setY(0);
    }

    protected ListItem<Being> makeListItem(Being being, Pane pane) {
        ListItem<Being> item = new ListItem<Being>(being, Being::toText) {
            @Override
            @FXML
            public void onEdit() {
                // This is stupid
                ListItem<Being> item = this;

                popup(new EditBeing(being) {
                    @FXML
                    public void onClose() {
                        item.setInternal(get());
                        popup.getContent().removeFirst();
                        popup.hide();
                    }
                });
            }

            @Override
            @FXML
            public void onDelete() {
                pane.getChildren().remove(this);
            }
        };

        pane.getChildren().add(item);

        return item;
    }

    protected ListItem<Resource> makeListItem(Resource resource, Pane pane) {
        ListItem<Resource> item = new ListItem<Resource>(resource, Resource::toText) {
            @Override
            @FXML
            public void onEdit() {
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

            @Override
            @FXML
            public void onDelete() {
                pane.getChildren().remove(this);
            }
        };

        pane.getChildren().add(item);

        return item;
    }

    protected ListItem<Key<User>> makeListItem(Key<User> key, Pane pane) {
        User user = APP.getUser(key);
        ListItem<Key<User>> item = new ListItem<Key<User>>(key, u -> user.getUsername()) {
            @Override
            @FXML
            public void onDelete() {
                pane.getChildren().remove(this);
            }
        };

        item.makeDeleteOnly();

        pane.getChildren().add(item);

        return item;
    }
}
