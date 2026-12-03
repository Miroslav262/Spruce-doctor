package services.earthengine;

import services.earthengine.model.AnalysisParameters;

import java.io.IOException;
import java.io.InputStream;

public interface IEarthEngineService {

    String testConnection() throws IOException, InterruptedException;

    InputStream computeNdmi(AnalysisParameters parameters) throws Exception;
    InputStream computeNdvi(AnalysisParameters parameters) throws Exception;
    InputStream computePri(AnalysisParameters parameters) throws Exception;
    InputStream computeCiRedEdge(AnalysisParameters parameters) throws Exception;
}