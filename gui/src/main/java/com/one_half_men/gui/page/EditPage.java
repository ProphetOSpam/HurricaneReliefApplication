package com.one_half_men.gui.page;

import com.one_half_men.app.ToText;
import com.one_half_men.app.being.Being;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.components.EditAid;
import com.one_half_men.gui.components.EditBeing;
import com.one_half_men.gui.components.ListItem;
import com.one_half_men.gui.Util;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Popup;

public abstract class EditPage extends BorderPane {
    protected static final HurricaneApplication APP = HurricaneApplication.getInstance();

    protected final Popup popup = new Popup();

    protected final boolean editable;

    protected void popup(Node node) {
        popup.getContent().add(node);

        popup.show(getScene().getWindow());
    }

    public EditPage() {
        this(true);
    }

    public EditPage(boolean editable) {
        this.editable = editable;

        popup.setX(0);
        popup.setY(0);
    }

    protected ListItem<Resource> makeListItemAid(Resource aid, Pane pane) {
        ListItem<Resource> item = new ListItem<Resource>(aid, ToText::toText) {
            @Override
            @FXML
            public void onEdit() {
                // This is stupid
                ListItem<Resource> self = this;

                // popup(new EditAid(being) {
                // @FXML
                // public void onClose() {
                // self.setInternal(get());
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

        if (!editable) {
            item.makeImmutable();
        }

        pane.getChildren().add(item);

        return item;
    }

    protected ListItem<Being> makeListItemBeing(Being being, Pane pane) {
        ListItem<Being> item = new ListItem<Being>(being, Being::toText) {
            @Override
            @FXML
            public void onEdit() {
                // This is stupid
                ListItem<Being> item = this;

                popup(new EditBeing(being) {
                    @FXML
                    public void onSave() {
                        item.setInternal(get());
                        onClose();
                    }

                    @FXML
                    public void onClose() {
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

        if (!editable) {
            item.makeImmutable();
        }

        pane.getChildren().add(item);

        return item;
    }

    protected ListItem<Resource> makeListItemResource(Resource resource, Pane pane) {
        ListItem<Resource> item = new ListItem<Resource>(resource, Resource::toText) {
            @Override
            @FXML
            public void onEdit() {
                ListItem<Resource> item = this;

                popup(new EditAid(getInternal()) {
                    @FXML
                    public void onSave() {
                        item.setInternal(get());
                        String icon = Util.getResourceIcon(item.getInternal());
                        if (icon != null) {
                            item.icon.setIconLiteral(icon);
                        }
                        onClose();
                    }

                    @FXML
                    public void onClose() {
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

        if (item.getInternal() != null) {
            String icon = Util.getResourceIcon(item.getInternal());
            if (icon != null) {
                item.icon.setIconLiteral(icon);
            }
        }

        if (!editable) {
            item.makeImmutable();
        }

        pane.getChildren().add(item);

        return item;
    }

    protected ListItem<Key<User>> makeListItemUser(Key<User> key, Pane pane) {
        User user = APP.getUser(key);
        ListItem<Key<User>> item = new ListItem<Key<User>>(key, u -> user.getUsername()) {
            @Override
            @FXML
            public void onDelete() {
                pane.getChildren().remove(this);
            }
        };

        if (!editable) {
            item.makeImmutable();
        } else {
            item.makeDeleteOnly();
        }

        pane.getChildren().add(item);

        return item;
    }
}
