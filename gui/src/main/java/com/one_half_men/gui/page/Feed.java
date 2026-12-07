package com.one_half_men.gui.page;

import java.io.IOException;

import com.gluonhq.charm.glisten.mvc.View;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.gui.components.FeedTile;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.FlowPane;

public class Feed extends View {
    public Feed() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Feed.fxml"));
        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    @FXML
    protected FlowPane mine;

    @FXML
    protected FlowPane pub;

    protected void addToPane(FeedModellable modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile(modellable.getFeedModel()));
    }
}
