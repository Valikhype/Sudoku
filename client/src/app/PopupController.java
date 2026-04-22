package app;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PopupController {

    @FXML
    private TextField txtUserName;
    MainController mainController;
    //метода се извиква в MainController да имаме връзка между двата прозореца.
    void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    ///////////////////////////////////
    //Долните методи извикват startGame със съответните параметри за различна сложност.
    @FXML
    private void initializeEasy(ActionEvent event) {
        mainController.startGame(1);
        mainController.setDifficulty("Easy");
        mainController.setUsername(txtUserName.getText());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    @FXML
    private void initializeMid(ActionEvent event) {
        mainController.startGame(2);
        mainController.setDifficulty("Normal");
        mainController.setUsername(txtUserName.getText());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    @FXML
    private void initializeHard(ActionEvent event) {
        mainController.startGame(3);
        mainController.setDifficulty("Hard");
        mainController.setUsername(txtUserName.getText());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}