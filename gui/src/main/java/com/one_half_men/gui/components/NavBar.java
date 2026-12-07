package com.one_half_men.gui.components;

import java.io.IOException;

import com.one_half_men.gui.App;
import com.one_half_men.gui.page.RequestsFeed;
import com.one_half_men.gui.page.SheltersFeed;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.HBox;

public class NavBar extends HBox {
    public NavBar() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("NavBar.fxml"));
        loader.setRoot(this);
        loader.setController(this);

        try {
            loader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    @FXML
    private MFXButton hurricanes;

    @FXML
    private MFXButton requests;

    @FXML
    private MFXButton shelters;

    @FXML
    private void onHurricanesAction(ActionEvent event) {
        System.out.println("Hurricanes Action");
    }

    @FXML
    private void onRequestsAction(ActionEvent event) {
        App.setRoot(new RequestsFeed());
    }

    @FXML
    private void onSheltersAction(ActionEvent event) {
        App.setRoot(new SheltersFeed());
    }
}
