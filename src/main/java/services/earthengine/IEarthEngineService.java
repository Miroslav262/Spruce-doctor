package services.earthengine;

import dataaccess.model.EarthEngineOperationStatus;

import java.io.IOException;

public interface IEarthEngineService {
    public String testConnection() throws IOException, InterruptedException ;

    public String getOperation(String operationName) throws IOException, InterruptedException ;
    public String startAnalysis(String geoJson) throws Exception;
    public EarthEngineOperationStatus getOperationStatus(String operationName) throws Exception;
}
