package com.one_half_men.gui;

import com.one_half_men.app.shelter.Resource;

import javafx.scene.Node;

public class Util {
    public static String getResourceIcon(Resource resource) {
        switch (resource) {
            case Resource.HumanCapacity r -> {
                return "mdi2h-human";
            }

            case Resource.AnimalCapacity r -> {
                return "mdi2p-paw";
            }

            case Resource.MedicalStaff r -> {
                return "mdi2m-medical-bag";
            }

            case Resource.WheelchairAccessible r -> {
                return "mdi2w-wheelchair-accessibility";
            }

            default -> {
                return null;
            }
        }
    }

    public static void disableNode(Node node) {
        node.setManaged(false);
        node.setVisible(false);
    }

    public static void enableNode(Node node) {
        node.setManaged(true);
        node.setVisible(true);
    }
}
