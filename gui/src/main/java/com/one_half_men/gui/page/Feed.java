package com.one_half_men.gui.page;

import java.util.Collection;
import java.util.Set;

import com.gluonhq.charm.glisten.mvc.View;
import com.one_half_men.app.db.Key;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.app.request.Request;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;
import com.one_half_men.gui.components.FeedTile;

import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;

public class Feed extends View {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    @FXML
    private FlowPane mine;

    @FXML
    private FlowPane pub;

    @FXML
    public void initialize() {
        Request[] testRequests = new Request[] {
                Request.builder()
                        .description(
                                "We are husband and husband in our 80s, our home of 35 years was destroyed in the hurricane. Bebop’s hand has a few cuts and scrapes")
                        .requiredResources(Set.of(
                                new Resource.HumanCapacity(2),
                                new Resource.AnimalCapacity(1),
                                new Resource.MedicalStaff()))
                        .requiredSpecialties(Set.of(new Specialty.Transportation(2, Set.of())))
                        .build(),
                Request.builder()
                        .description("TEST")
                        .requiredResources(Set.of(new Resource.MedicalStaff(), new Resource.WheelchairAccessible()))
                        .build()
        };

        for (Request request : testRequests) {
            addToPane(request, mine);
            addToPane(request, pub);
        }

        // for (Key<Request> key : APP.getLoggedInUser().get().getOwnedRequests()) {
        // Request request = APP.getRequest(key);
        // addToPane(request, mine);
        // }
    }

    private void addToPane(FeedModellable modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile(modellable.getFeedModel()));
    }
}
