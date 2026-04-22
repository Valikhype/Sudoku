@echo off
java "-Dprism.order=sw" --enable-native-access=javafx.graphics --module-path ./javafx-25/lib --add-modules gridButton,javafx.controls,javafx.fxml,javafx.media,javafx.graphics -jar client.jar
pause