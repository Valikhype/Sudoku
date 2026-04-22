package algorithms;

import java.rmi.RemoteException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MatrixGeneratorHelper {
    private static Random rand = new Random();
    private static List<Integer> numberList = Arrays.asList(1,2,3,4,5,6,7,8,9);

     static int[][] generateGrid(int attempts) {
        int[][] grid =  new int[9][9];
        fillGrid(grid);
        while(attempts > 0){
            int row = rand.nextInt(0,9);
            int col = rand.nextInt(0,9);
            while(grid[row][col] == 0){
                row = rand.nextInt(0,9);
                col = rand.nextInt(0,9);
            }
            int backup = grid[row][col];
            grid[row][col] = 0;

            int [][] copyGrid = new int [9][9];
            for(int i = 0; i < 9; i++){
                for(int j = 0; j < 9; j++){
                    copyGrid[i][j] = grid[i][j];
                }
            }
            if(countSolutions(copyGrid)>1){
                grid[row][col]=backup;
            }
            attempts -= 1;
        }
        return grid;
    }
     static int[][] solveMatrixHelper(int[][] grid) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid[row][col] == 0) {
                    for (int value = 1; value <= 9; value++) {
                        if (!inRow(grid, row, value) &&
                                !inCol(grid, col, value) &&
                                !inBox(grid, row, col, value)) {

                            grid[row][col] = value;

                            int[][] solved = solveMatrixHelper(grid);
                            if (solved != null) {
                                return solved;
                            }
                            grid[row][col] = 0;
                        }
                    }
                    return null;
                }
            }
        }
        return grid;
    }

    static int countSolutions(int[][] grid){
        if(!isValid9x9(grid)) return -1;
        int counter = 0;
        for (int i = 0; i < 81; i++) {
            int row = i/9;
            int col = i%9;
            if(grid[row][col] == 0) {
                for(int value=1;value<10;value++) {
                    if (!inRow(grid, row, value) &&
                            !inCol(grid, col, value) &&
                            !inBox(grid, row, col, value)) {

                        grid[row][col] = value;
                        if (checkGrid(grid)) {
                            counter++;
                        } else {
                            counter += countSolutions(grid);
                        }
                    }
                }
                grid[row][col] = 0;
                return counter;
            }
        }
        return counter;
    }
     static boolean fillGrid(int[][] grid) {
        if(!isValid9x9(grid)) return false;
        for (int i = 0; i < 81; i++) {
            int row = i / 9;
            int col = i % 9;

            if (grid[row][col] == 0) {
                Collections.shuffle(numberList);
                for (int value : numberList) {
                    if (!inRow(grid, row, value) &&
                            !inCol(grid, col, value) &&
                            !inBox(grid, row, col, value)) {
                        grid[row][col] = value;
                        if (checkGrid(grid)) {
                            return true;
                        }
                        else if (fillGrid(grid)) {
                            return true;
                        }
                    }
                }
                grid[row][col] = 0;
                return false;
            }
        }
        return true;
    }

    //Validation methods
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
    private static boolean isValid9x9(int[][] grid) {
        if (grid.length != 9) return false;

        for (int i = 0; i < 9; i++) {
            if (grid[i].length != 9) return false;
        }
        return true;
    }
    private static boolean checkGrid(int[][] grid) {
        for (int[] row : grid)
            for (int val : row)
                if (val == 0) return false;
        return true;
    }
}
