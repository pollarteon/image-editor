module com.image_editor {
    requires java.base;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires java.desktop;
    requires javafx.graphics;

    opens com.image_editor.UI to javafx.fxml;
    exports com.image_editor.UI;
}