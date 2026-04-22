module client {
    requires java.rmi;
    requires java.logging;
    requires shared;

    requires javafx.controls;
    requires javafx.fxml;
    requires gridButton;
    requires javafx.media;


    opens app to javafx.fxml;
    exports app;
}
