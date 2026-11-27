package services.earthengine;

import java.io.IOException;

public interface IEarthEngineService {
    public String testConnection() throws IOException, InterruptedException ;

    public String getOperation(String operationName) throws IOException, InterruptedException ;
}
