package services.earthengine;

import configuration.Configurator;

import java.io.IOException;

public class EarthEngineService implements IEarthEngineService{

    private final EarthEngineApiClient apiClient;
    private final String projectId;

    public EarthEngineService(
            EarthEngineApiClient apiClient,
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
}