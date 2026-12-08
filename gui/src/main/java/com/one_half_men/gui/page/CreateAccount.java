package com.one_half_men.gui.page;

import com.one_half_men.app.db.Key;
import com.one_half_men.app.error.AccountCreationError;
import com.one_half_men.app.hurricane_application.HurricaneApplication;
import com.one_half_men.app.user.User;
import com.one_half_men.gui.App;
import com.one_half_men.gui.components.EditUser;

import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class CreateAccount {
    private static final HurricaneApplication APP = HurricaneApplication.getInstance();

    @FXML
    private MFXTextField username;

    @FXML
    private MFXPasswordField password;

    @FXML
    private MFXPasswordField confirmPassword;

    @FXML
    private Label accountCreationError;

    @FXML
    private void onPasswordFieldKeyPressed(KeyEvent key) {
        if (key.getCode() == KeyCode.ENTER)
            createAccount();
    }

    @FXML
    private void createAccount() {
        if (!password.getText().equals(confirmPassword.getText())) {
            accountCreationError.setText("Passwords do not match");
            return;
        }

        try {
            Key<User> key = APP.createAccount(username.getText(), password.getText());
            User user = APP.getUser(key);
            // App.setRoot("page/Login");
            App.setRoot(new EditUser(user));
        } catch (AccountCreationError e) {
            accountCreationError.setText(e.toText());
            System.err.println(e);
            return;
        }

        System.out.println("Created the account");
    }
}
