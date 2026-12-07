open module com.one_half_men.gui {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive java.desktop;

    requires lombok;

    requires fr.brouillard.oss.cssfx;

    requires transitive com.one_half_men.app;

    requires MaterialFX;
    requires com.gluonhq.charm.glisten;

    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;

    exports com.one_half_men.gui;
    exports com.one_half_men.gui.components;
}
