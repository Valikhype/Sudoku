package algorithms;

import org.junit.Assert;
import org.junit.Test;

import java.rmi.RemoteException;


public class MatrixGeneratorHelperTest {
    int[][] grid = new  int[9][9];

    //Test that generateGrid makes grids with exactly one solution:
    @Test
    public void generateGrid() throws RemoteException {
        MatrixGenerator generator = new MatrixGenerator();
        int[][] grid = generator.generateHardMatrix();
        Assert.assertEquals(1, MatrixGeneratorHelper.countSolutions(grid));
    }
    //Test that countSolutions returns 1 when there is one solution.
    @Test
    public void countSolutions() {
        MatrixGeneratorHelper.fillGrid(grid);
        grid[8][8] = 0;
        int a = MatrixGeneratorHelper.countSolutions(grid);
        Assert.assertEquals(1, a);
    }
    //Test that fillGrid returns false when there is no solution.
    @Test
    public void fillGrid() {
        int[][] grid = new  int[9][9];
        int[][] grid2 = new int[10][10];
        int[][] grid3 = new int[10][10];
        MatrixGeneratorHelper.fillGrid(grid3);
        grid3[0][0] = 2;
        grid3[0][1] = 2;
        grid3[2][2] = 0;
        MatrixGeneratorHelper.fillGrid(grid);
        Assert.assertEquals(true, MatrixGeneratorHelper.fillGrid(grid));
        Assert.assertEquals(false, MatrixGeneratorHelper.fillGrid(grid2));
        Assert.assertEquals(false, MatrixGeneratorHelper.fillGrid(grid2));
    }

}