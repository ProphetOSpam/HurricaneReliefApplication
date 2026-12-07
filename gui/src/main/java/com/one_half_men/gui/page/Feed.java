package com.one_half_men.gui.page;

import com.gluonhq.charm.glisten.mvc.View;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.FeedTile;

import io.github.palexdev.materialfx.controls.MFXTextField;

import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;

public class Feed extends View {
    public Feed() {
        App.basicLoader(this, getClass().getResource("Feed.fxml"));
    }

    @FXML
    protected FlowPane mine;

    @FXML
    protected FlowPane pub;

    protected <T> void addToPane(FeedModellable<T> modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile<T>(modellable.getFeedModel()));
    }
}
