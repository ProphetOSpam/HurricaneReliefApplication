open module com.one_half_men.gui {
    requires javafx.base;
    requires javafx.fxml;
    requires transitive java.desktop;
    requires transitive javafx.controls;
    requires transitive javafx.graphics;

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
