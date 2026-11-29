package services.earthengine;

import dataaccess.model.EarthEngineOperationStatus;
import services.earthengine.model.NdmiAnalysisParameters;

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

    InputStream downloadResult(String requestBody) throws Exception;
    InputStream computeNdmi(
            NdmiAnalysisParameters parameters
    ) throws Exception;
    InputStream computeNdvi(
            NdmiAnalysisParameters parameters
    ) throws Exception;
}