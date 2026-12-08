package com.one_half_men.gui.page;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.one_half_men.app.being.Person;
import com.one_half_men.app.being.PhoneNumber;
import com.one_half_men.app.db.Key;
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

        Request[] requests = new Request[] {
                Request.builder()
                        .author(lash)
                        .description(
                                "We are husband and husband in our 80s, our home of 35 years was destroyed in the hurricane. Bebop’s hand has a few cuts and scrapes")
                        .location(new Coordinates(100.0, 100.0))
                        .beings(new HashSet<>(Set.of(
                                new Person("Jacob",
                                        "Lash",
                                        LocalDate.now(),
                                        List.of(),
                                        new PhoneNumber("864", "124", "543")))))
                        .requiredResources(new HashSet<>(Set.of(
                                new Resource.HumanCapacity(2),
                                new Resource.AnimalCapacity(1),
                                new Resource.MedicalStaff())))
                        .requiredSpecialties(new HashSet<>(Set.of(new Specialty.Transportation(2, Set.of()))))
                        .participants(new HashSet<>(Set.of(bebop)))
                        .build(),

                // Request.builder()
                // .description("TEST")
                // .requiredResources(Set.of(new Resource.MedicalStaff(), new
                // Resource.WheelchairAccessible()))
                // .build()
        };

        for (Request request : requests) {
            Key<Request> key = APP.createRequest(request);
            addToPane(key, request, mine);
            addToPane(key, request, pub);
        }

        // for (Key<Request> key : APP.getLoggedInUser().get().getOwnedRequests()) {
        // Request request = APP.getRequest(key);
        // addToPane(request, mine);
        // }
    }

    @Override
    protected <T> void addToPane(FeedModellable<T> modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile<T>(modellable.getFeedModel(), pane == mine) {
            @FXML
            @Override
            public void onPressed(MouseEvent event) {
                App.setRoot(new EditRequest((Request) model.modelled, editable));
            }
        });
    }
}
