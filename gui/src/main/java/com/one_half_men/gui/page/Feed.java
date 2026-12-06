package com.one_half_men.gui.page;

import com.gluonhq.charm.glisten.mvc.View;
import com.one_half_men.app.hurricane_application.HurricaneApplication;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class Feed extends View {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    @FXML
    private Label username;

    @FXML
    public void initialize() {
        String user = APP.getLoggedInUser().get().getUsername();
        username.setText(String.format("Username: %s", user));
    }
}
