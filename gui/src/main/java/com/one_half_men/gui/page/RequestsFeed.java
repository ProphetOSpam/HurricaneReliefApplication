package com.one_half_men.gui.page;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.one_half_men.app.being.Person;
import com.one_half_men.app.being.PhoneNumber;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.db.RequestDb;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.location.Coordinates;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.app.request.Request;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;
import com.one_half_men.app.user.User;
import com.one_half_men.app.user.UserQuery;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.FeedTile;

import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;

public class RequestsFeed extends Feed {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    @FXML
    public void initialize() {
        Key<User> lash = APP.searchUser(UserQuery.builder().username(Optional.of("lash")).build()).iterator()
                .next();
        Key<User> bebop = APP.searchUser(UserQuery.builder().username(Optional.of("bebop")).build()).iterator()
                .next();

        for (var entry : RequestDb.getInstance().base.getEntries().entrySet()) {
            if (entry.getValue().getAuthor().equals(APP.getLoggedInUserKey().get())) {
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
                App.setRoot(new EditRequest((Key<Request>) key, editable));
            }
        });
    }
}
