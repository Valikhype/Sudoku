package app;

import com.MatrixGenerationService;


import components.gridButtonObj;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class MainController {
    //Ако на някои методи няма коментар, значи са описани подробно в README файла.
    private final MatrixGenerationService generator;

    private ArrayList<int[][]> allGrids = new ArrayList<int[][]>();
    private String username;
    private String difficulty;
    boolean gameRunning;
    boolean win;
    private Timeline timeline;
    private int secondsElapsed = 0;
    private int[][] currGrid = new int[9][9];
    private int[][] prevGrid = new int[9][9];
    private int[][] startGrid = new int[9][9];
    private int[] selectedCell = {-1,-1};

    //////////////////
    //FXML fields:
    @FXML
    private Button btnNewGame; //бутон за нова игра
    @FXML
    private GridPane sudokuGrid; //решетка, която съдържа бутоните от cells
    @FXML
    private GridPane numbersGrid; //решетка, която съдържа бутоните от numbers
    @FXML
    private Button[] numbers = new Button[9]; //массив със бутоните, които променят числото в избраната клетка.
    @FXML
    private Label lblTimer; //текстово поле за таймера
    @FXML
    private Button[][] cells = new Button[9][9]; // массив със бутоните, които представят клетка в решетката.
    /////////////////////////
    //Constructor and setters:
    public MainController() {
        this.generator = RmiClientProvider.getMatrixService();
    }
    public void setUsername(String username) {
        if(username.equals("")) {
            username = "Unknown";
        }
        this.username = username;
    }
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    /////////////////
    //Runtime methods:
    
    //инициализация на прозореца по дефолт.
    @FXML
    public void initialize() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                gridButtonObj btn = new gridButtonObj();
                btn.setPrefSize(60, 60);

                if(currGrid[i][j] != 0){
                    btn.setText(currGrid[i][j] + "");
                }

                final int row = i;
                final int col = j;
                btn.setOnAction(e -> selectCell(row, col));
                cells[i][j] = btn;
                sudokuGrid.add(btn, j, i);
            }
        }
        for (int i = 0; i < 9; i++) {
            {
                Button btn = new Button();
                btn.setPrefSize(80, 80);
                btn.setStyle("-fx-background-color: white; -fx-text-fill: #3485D6; -fx-font-size: 23px; -fx-background-radius: 2;");
                btn.setText((i+1) +"");

                final int row = (i%3);
                final int col = (i/3);
                final int num = i+1;
                btn.setOnAction(e -> updateGrid(num));
                numbers[i] = btn;
                numbersGrid.add(btn, row, col);
            }
        }

        Platform.runLater(() -> {
            try {
                showPopup();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsElapsed++;
            lblTimer.setText(formatTime(secondsElapsed));
        }));
        timeline.setCycleCount(Animation.INDEFINITE);

    }
    @FXML
    public void updateGrid(int el){
        if(!gameRunning){
            showAlert("The Game is Stopped", "The game is not running at the moment");
            return;
        }
        if(!gameGoing(selectedCell[0],selectedCell[1])){
            showAlert("Invalid input", "You have not selected a cell");
            return;
        }
        else if(currGrid[selectedCell[0]][selectedCell[1]] != 0){
            showAlert("Invalid input", "The cell you selected is not empty");
            return;
        }
        else if(!isValid(selectedCell[0],selectedCell[1],currGrid,el)){
            showAlert("Invalid input", "The number you selected is invalid");
            return;
        }
        int[][] old = new int[9][9];
        for(int j=0;j<9;j++){
            for(int k=0;k<9;k++){
                old[j][k] = prevGrid[j][k];
            }
        }
        for(int j=0;j<9;j++){
            for(int k=0;k<9;k++){
                prevGrid[j][k] = currGrid[j][k];
            }
        }
        currGrid[selectedCell[0]][selectedCell[1]] = el;
        loadGrid();
        allGrids.add(old);
        if(hasWon(currGrid)){
            win = true;
            gameRunning = false;
            startAndEnd();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("YOU WIN!");
            Label content = new Label("The game is finished. Congratulations!");
            content.setWrapText(true);
            content.setStyle("-fx-font-size: 18px; -fx-font-family: 'Segoe UI';");

            alert.getDialogPane().setContent(content);

            alert.showAndWait();
        }
    }
    // зарежда решетката от currGrid в UI.
    @FXML
    private void loadGrid(){
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if(currGrid[i][j] != 0) {
                    cells[i][j].setText(currGrid[i][j]+"");
                }
                else{
                    cells[i][j].setText("");
                }

            }
        }
    }
    //връща решетката на една стъпка назад, запазвайки избраната клетка.
    @FXML
    public void redo(){
        if(!gameRunning){
            showAlert("The Game is Stopped", "The game is not running at the moment");
            return;
        }
        if(selectedCell==null || selectedCell[0] < 0 || selectedCell[1] < 0){
            showAlert("Invalid operation", "You have not done a move");
            return;
        }
        for(int j=0;j<9;j++){
            for(int k=0;k<9;k++){
                currGrid[j][k] = prevGrid[j][k];
            }
        }
        loadGrid();
    }
    //връща решетката на една стъпка назад, може да се ползва произволен брой пъти докато не постигнем началото.
    @FXML
    public void undo() {
        if(!gameRunning){
            showAlert("The Game is Stopped", "The game is not running at the moment");
            return;
        }
            if (selectedCell != null && selectedCell[0] != -1 && selectedCell[1] != -1) {
                cells[selectedCell[0]][selectedCell[1]].setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
            }
            for (int j = 0; j < 9; j++) {
                for (int k = 0; k < 9; k++) {
                    currGrid[j][k] = prevGrid[j][k];
                }
            }
            if(allGrids.size()>1) {
               int[][] last = allGrids.getLast();
                for (int j = 0; j < 9; j++) {
                    for (int k = 0; k < 9; k++) {
                        prevGrid[j][k] = last[j][k];
                    }
                }
                allGrids.removeLast();
            }
            selectCell(-1,-1);
            loadGrid();
    }
    //избираме нова клетка, и зареждаме промяната в JavaFx UI.
    @FXML
    private void selectCell(int row, int col) {
        if(selectedCell[0]==-1 && row == -1){
            return;
        }
        if(row==-1 && col==-1){
            (cells[selectedCell[0]][selectedCell[1]]).setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
            for (int i = 0; i < 9; i++) {
                cells[selectedCell[0]][i].setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
                cells[i][selectedCell[1]].setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");

            }
            selectedCell[0] = -1;
            selectedCell[1] = -1;
            return;
        }
        if(selectedCell != null) {
            if(selectedCell[0]!=-1) {
                (cells[selectedCell[0]][selectedCell[1]]).setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
                for (int i = 0; i < 9; i++) {
                    cells[selectedCell[0]][i].setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
                    cells[i][selectedCell[1]].setStyle("-fx-background-color: white; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");

                }
            }
        }
        selectedCell[0] = row;
        selectedCell[1] = col;
        for (int i = 0; i < 9; i++) {
            cells[selectedCell[0]][i].setStyle("-fx-background-color: #78CEF4; -fx-opacity: 0.5; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");
            cells[i][selectedCell[1]].setStyle("-fx-background-color: #78CEF4; -fx-opacity: 0.5; -fx-font-size: 21px;-fx-background-radius: 0;-fx-padding: 0;");

        }
        cells[selectedCell[0]][selectedCell[1]].setStyle("-fx-background-color: #78CEF4; -fx-font-size: 24px;-fx-background-radius: 0;-fx-padding: 0;");
    }
    ///////////////////////////////////////////
    //Methods for starting and ending the game:
    @FXML
    public void startAndEnd(){
        if(btnNewGame.getText().equals("NEW GAME")){
            try {
                showPopup();
            }
            catch (Exception e){
                e.printStackTrace();
            }
            btnNewGame.setText("RESIGN");
        }
        else if(btnNewGame.getText().equals("RESIGN")){
            btnNewGame.setText("NEW GAME");
            stopGame();
        }
    }
    //започва играта
    public void startGame(int difficulty){
        win = false;
        lblTimer.setText(formatTime(secondsElapsed));
        timeline.play();
        setGrid(difficulty);
        gameRunning = true;
    }
    //преключва играта, зареждайки в решетката решението на играта. Извиква метода recordGame за сериализацията в файл.
    public void stopGame() {
        gameRunning = false;
        try {
            int[][] newGrid = generator.solveMatrix(startGrid);
            for(int j=0;j<9;j++){
                for(int k=0;k<9;k++){
                    currGrid[j][k] = newGrid[j][k];
                }
            }
        } catch (Exception e){
            e.printStackTrace();
        }
        loadGrid();
        try {
            generator.recordGame(username, difficulty, win, lblTimer.getText());
        }catch (Exception e){}
        timeline.stop();
        secondsElapsed = 0;
        lblTimer.setText(formatTime(secondsElapsed));
        allGrids.clear();
    }
    //отваря нов прозорец с избора на сложност на новата игра.
    @FXML
    private void showPopup() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/popup.fxml"));
        Parent root = loader.load();

        PopupController popupController = loader.getController();
        popupController.setMainController(this);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));

        stage.setOnCloseRequest(event -> {
            event.consume();
        });

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.show();
    }
    public void setGrid(int difficulty){
        int[][] grid = new int[9][9];
        if(difficulty == 1){
            try {
                grid = generator.generateEasyMatrix();
            }catch (RemoteException e){
                throw new RuntimeException(e);
            }
        }
        if(difficulty == 2){
            try {
                grid = generator.generateMediumMatrix();
            }catch (RemoteException e){
                throw new RuntimeException(e);
            }
        }
        if(difficulty == 3){
            try {
                grid = generator.generateHardMatrix();
            }catch (RemoteException e){
                throw new RuntimeException(e);
            }
        }
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                currGrid[i][j] = grid[i][j];
                prevGrid[i][j] = grid[i][j];
                startGrid[i][j] = grid[i][j];
            }
        }
        loadGrid();
    }
    //////////////////////////
    //Check that the game is valid:
    private boolean gameGoing(int row, int col ){
        return (row!=-1)&& (col!=-1) && gameRunning;
    }
    private static boolean isValid(int row, int col, int[][] grid, int value){
        return  !(inRow(grid, row, value) || inCol(grid, col, value)
                || inBox(grid, row, col, value));
    }
    private boolean hasWon(int[][] grid){
        for(int j=0;j<9;j++){
            for(int k=0;k<9;k++){
                if(grid[j][k] == 0){
                    return false;
                }
            }
        }
        return true;
    }
    //////////////////////////////////////////////////
    //Check that number is valid to be put in the grid:
    private static boolean inRow(int[][] grid, int row, int value){
        for (int i = 0; i < 9; i++) {
            if (grid[row][i] == value) return true;
        }
        return false;
    }
    private static boolean inCol(int[][] grid, int col, int value){
        for (int i = 0; i < 9; i++) {
            if (grid[i][col] == value) return true;
        }
        return false;
    }
    private static boolean inBox(int[][] grid, int row, int col, int value){
        for (int i = (row / 3) * 3; i < ((row / 3) * 3)+3; i++) {
            for (int j =(col / 3) * 3; j < ((col / 3) * 3)+3; j++) {
                if(grid[i][j] == value) return true;
            }
        }
        return false;
    }
    /// ////////////////////
    //Help method for timer:
    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    //Show alert method
    private void showAlert(String title, String label){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);

        Label content = new Label(label);
        content.setWrapText(true);
        content.setStyle("-fx-font-size: 18px; -fx-font-family: 'Segoe UI';");

        alert.getDialogPane().setContent(content);
        alert.showAndWait();
        return;
    }


}
