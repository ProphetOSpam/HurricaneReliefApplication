package com.one_half_men.gui.page;

import java.util.Set;

import com.one_half_men.app.db.Key;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.models.FeedModellable;
import com.one_half_men.app.shelter.Resource;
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
        Shelter[] shelters = new Shelter[] {
                Shelter.builder()
                        .name("The Bear Pit")
                        .resources(Set.of(
                                new Resource.HumanCapacity(2),
                                new Resource.AllowedPets(Set.of()),
                                new Resource.WheelchairAccessible()))
                        .build(),

                Shelter.builder()
                        .name("The Baroness")
                        .resources(Set.of(
                                new Resource.HumanCapacity(50),
                                new Resource.AllowedPets(Set.of())))
                        .build()
        };

        for (Shelter shelter : shelters) {
            Key<Shelter> key = APP.createShelter(shelter);

            addToPane(key, shelter, mine);
            addToPane(key, shelter, pub);
        }

        // for (Key<Shelter> key : APP.getLoggedInUser().get().getOwnedShelters()) {
        // Shelter shelter = APP.getShelter(key);
        // addToPane(shelter, mine);
        // }
    }

    @Override
    protected <T> void addToPane(FeedModellable<T> modellable, FlowPane pane) {
        pane.getChildren().add(new FeedTile<T>(modellable.getFeedModel(), pane == mine) {
            @FXML
            @Override
            public void onPressed(MouseEvent event) {
                App.setRoot(new EditShelter((Shelter) model.modelled, editable));
            }
        });
    }
}
