package com.one_half_men.gui.page;

import com.one_half_men.app.db.Key;
import com.one_half_men.app.db.ShelterDb;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.app.shelter.Shelter;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.FeedTile;

import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;

public class SheltersFeed extends Feed {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    @FXML
    public void initialize() {
        for (var entry : ShelterDb.getInstance().base.getEntries().entrySet()) {
            if (entry.getValue().getOwner().equals(APP.getLoggedInUserKey().get())) {
                addToPane(entry.getKey(), entry.getValue(), mine);
            } else {
                addToPane(entry.getKey(), entry.getValue(), pub);
            }
        }
    }

    @Override
    protected <T> void addToPane(Key<T> key, FeedModellable<T> modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile<T>(key, modellable.getFeedModel(), pane == mine) {
            @FXML
            @Override
            public void onPressed(MouseEvent event) {
                App.setRoot(new EditShelter((Key<Shelter>) key, editable));
            }
        });
    }

    @FXML
    public void add() {
        App.setRoot(new EditShelter(
                APP.createShelter(Shelter.builder().owner(APP.getLoggedInUserKey().get()).build()),
                true));
    }
}
