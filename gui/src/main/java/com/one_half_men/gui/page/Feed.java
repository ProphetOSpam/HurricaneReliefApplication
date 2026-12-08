package com.one_half_men.gui.page;

import com.gluonhq.charm.glisten.mvc.View;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;

public abstract class Feed extends View {
    public Feed() {
        App.basicLoader(this, Feed.class.getResource("Feed.fxml"));
    }

    @FXML
    protected MFXButton add;

    @FXML
    protected FlowPane mine;

    @FXML
    protected FlowPane pub;

    protected abstract <T> void addToPane(Key<T> key, FeedModellable<T> modellable, FlowPane pane);
}
