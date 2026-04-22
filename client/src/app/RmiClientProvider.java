package app;

import com.MatrixGenerationService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiClientProvider {
    //създава се връзка с RMI регистъра
    public static MatrixGenerationService getMatrixService() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            return (MatrixGenerationService) registry.lookup("MatrixGenerator");
        } catch (Exception e) {
            throw new RuntimeException("RMI connection failed", e);
        }
    }
}
