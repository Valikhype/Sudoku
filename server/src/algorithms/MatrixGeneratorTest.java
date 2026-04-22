package algorithms;

import com.MatrixGenerationService;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MatrixGeneratorTest {
    public static void main(String[] args) {
        String RemoteObjName = "MatrixGenerator";

        MatrixGenerationService o;
        try {
            o = new MatrixGenerator();

            Registry registry = LocateRegistry.createRegistry( 1099);

            registry.rebind(RemoteObjName, o);
            System.out.printf("Remote object named: %s is registered. Registry is running ...%n", RemoteObjName);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
