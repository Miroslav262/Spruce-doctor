package services.earthengine;

import dataaccess.model.EarthEngineOperationStatus;

import java.io.IOException;
import java.io.InputStream;

public interface IEarthEngineService {

    String testConnection() throws IOException, InterruptedException;

    String getOperation(String operationName)
            throws IOException, InterruptedException;

    String startAnalysis(String geoJson) throws Exception;

    EarthEngineOperationStatus getOperationStatus(
            String operationName
    ) throws Exception;

    InputStream downloadResult(String operationName) throws Exception;
}