package com;

import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MatrixGenerationService extends Remote {
    int[][] generateEasyMatrix() throws RemoteException;
    int[][] generateMediumMatrix() throws RemoteException;
    int[][] generateHardMatrix() throws RemoteException;
    int[][] solveMatrix(int[][] grid) throws RemoteException;
    void recordGame(String username, String difficulty, boolean solved, String timer) throws IOException, RemoteException;
}
