package services.earthengine;

import configuration.Configurator;
import dataaccess.model.EarthEngineOperationStatus;

import java.io.IOException;

public class EarthEngineService implements IEarthEngineService{

    private final IEarthEngineApiClient apiClient;
    private final String projectId;

    public EarthEngineService(
            IEarthEngineApiClient apiClient,
            Configurator configurator
    ) {
        this.apiClient = apiClient;
        this.projectId = configurator.GOOGLE_CLOUD_PROJECT_ID;
    }

    public String testConnection()
            throws IOException, InterruptedException {

        return apiClient.get(
                "/projects/earthengine-public/assets/LANDSAT"
        );
    }

    public String getOperation(String operationName)
            throws IOException, InterruptedException {

        return apiClient.get(
                "/" + operationName
        );
    }

    public String startAnalysis(String geoJson) throws Exception {
        throw new UnsupportedOperationException(
                "Analysis export is not implemented yet"
        );
    }

    public EarthEngineOperationStatus getOperationStatus(
            String operationName
    ) throws Exception {
        throw new UnsupportedOperationException(
                "Operation status parsing is not implemented yet"
        );
    }
}