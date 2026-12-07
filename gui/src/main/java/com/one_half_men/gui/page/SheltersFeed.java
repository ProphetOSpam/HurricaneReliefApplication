package com.one_half_men.gui.page;

import java.util.Set;

import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.shelter.Shelter;

import javafx.fxml.FXML;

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
            addToPane(shelter, mine);
            addToPane(shelter, pub);
        }

        // for (Key<Shelter> key : APP.getLoggedInUser().get().getOwnedShelters()) {
        // Shelter shelter = APP.getShelter(key);
        // addToPane(shelter, mine);
        // }
    }

}
