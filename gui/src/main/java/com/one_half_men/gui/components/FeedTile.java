package com.one_half_men.gui.components;

import java.util.Optional;

import org.kordamp.ikonli.javafx.FontIcon;

import com.one_half_men.app.db.Key;
import com.one_half_men.app.models.FeedModel;
import com.one_half_men.app.shelter.Resource;
import com.one_half_men.app.user.Specialty;
import com.one_half_men.gui.App;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class FeedTile<T> extends VBox {
    public FeedTile(Key<T> key, FeedModel<T> model, boolean editable) {
        this.key = key;
        this.model = model;
        this.editable = editable;

        App.basicLoader(this, FeedTile.class.getResource("FeedTile.fxml"));
    }

    private final Key<T> key;

    private final FeedModel<T> model;

    protected final boolean editable;

    @FXML
    private Node root;

    @FXML
    private Text description;

    @FXML
    private Text distance;

    @FXML
    private HBox chips;

    private MFXButton createButton(String text, String iconCode) {
        FontIcon icon = new FontIcon(iconCode);
        icon.setIconSize(24);

        MFXButton button = new MFXButton();
        button.setText(text);
        button.setGraphic(icon);
        button.setContentDisplay(ContentDisplay.RIGHT);

        return button;
    }

    @FXML
    public void initialize() {
        if (model.description.isPresent()) {
            if (model.isTitle) {
                description.setFont(Font.font(22));
            }

            description.setText(model.description.get());
        }

        distance.setText(String.format("%.1f mi away", model.distance.getAsDouble()));

        var children = chips.getChildren();

        if (model.resources.isPresent()) {
            for (Resource resource : model.resources.get()) {
                String iconCode;
                Optional<Integer> value = Optional.empty();

                switch (resource) {
                    case Resource.HumanCapacity r -> {
                        iconCode = "mdi2h-human";
                        value = Optional.of(r.remaining());
                    }

                    case Resource.AnimalCapacity r -> {
                        iconCode = "mdi2p-paw";
                        value = Optional.of(r.remaining());
                    }

                    case Resource.MedicalStaff r -> {
                        iconCode = "mdi2m-medical-bag";
                    }

                    case Resource.WheelchairAccessible r -> {
                        iconCode = "mdi2w-wheelchair-accessibility";
                    }

                    default -> {
                        continue;
                    }
                }

                children.add(createButton(value.isPresent() ? String.valueOf(value.get()) : "", iconCode));
            }
        }

        if (model.specialties.isPresent()) {
            for (Specialty specialty : model.specialties.get()) {
                String iconCode;
                Optional<Integer> value = Optional.empty();

                switch (specialty) {
                    case Specialty.Transportation s -> {
                        iconCode = "mdi2c-car";
                        value = Optional.of(s.getCapacity());
                    }

                    default -> {
                        continue;
                    }
                }

                children.add(createButton(value.isPresent() ? String.valueOf(value.get()) : "", iconCode));
            }
        }
    }

    @FXML
    protected void onPressed(MouseEvent event) {
    }
}
