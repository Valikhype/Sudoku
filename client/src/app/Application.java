package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("view/view.fxml")
        );
        Scene scene = new Scene(loader.load());

        stage.setTitle("SUDOKU");
        stage.setScene(scene);
        MusicPlayer.playMusic();
        stage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
