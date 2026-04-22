package algorithms;

import com.MatrixGenerationService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Random;


public class MatrixGenerator extends UnicastRemoteObject implements MatrixGenerationService {
    public MatrixGenerator() throws RemoteException{}
    static Random rand = new Random();

    @Override
    public void recordGame(String username, String difficulty, boolean solved, String timer) throws IOException, RemoteException {
        File file = new File("Records.txt");
        if (!file.exists()) {
            file.createNewFile();
        }
        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write("User: "+ username + "; Difficulty: " + difficulty+ "; Solved: "+solved+"; Time: "+ timer+ "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Override
    public int[][] solveMatrix(int[][] grid) throws RemoteException {
        int[][] solvedGrid = MatrixGeneratorHelper.solveMatrixHelper(grid);
        int[][] result = new int[9][9];
        for(int i = 0; i < 9; i++){
            for(int j = 0; j < 9; j++){
                result[i][j] = solvedGrid[i][j];
            }
        }
        return result;
    }
    @Override
    public int[][] generateEasyMatrix() throws RemoteException{
        return MatrixGeneratorHelper.generateGrid(10);
    }
    @Override
    public int[][] generateMediumMatrix() throws RemoteException {
        return MatrixGeneratorHelper.generateGrid(30);
    }
    @Override
    public int[][] generateHardMatrix() throws RemoteException {
        return MatrixGeneratorHelper.generateGrid(70);
    }
}
