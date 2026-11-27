package services.earthengine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.ReadChannel;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import configuration.Configurator;
import dataaccess.model.EarthEngineOperationStatus;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;

public class EarthEngineService implements IEarthEngineService{

    private final IEarthEngineApiClient apiClient;
    private final String projectId;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Storage storage;

    public EarthEngineService(
            IEarthEngineApiClient apiClient,
            Configurator configurator
    ) {
        this.apiClient = apiClient;
        this.projectId = configurator.GOOGLE_CLOUD_PROJECT_ID;
        this.storage = StorageOptions.getDefaultInstance().getService();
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


    @Override
    public InputStream downloadResult(String operationName) throws Exception {

        String operationJson = getOperation(operationName);

        JsonNode root = objectMapper.readTree(operationJson);

        JsonNode destinationUris =
                root.path("metadata").path("destinationUris");

        if (!destinationUris.isArray() || destinationUris.isEmpty()) {
            throw new IOException(
                    "No destination URIs found for operation: " + operationName
            );
        }

        if (destinationUris.size() != 1) {
            throw new IOException(
                    "Expected one exported file, but found "
                            + destinationUris.size()
                            + ". Multi-file export is not supported yet."
            );
        }

        String destinationUri = destinationUris.get(0).asText();

        if (!destinationUri.startsWith("gs://")) {
            throw new IOException(
                    "Unsupported export destination: " + destinationUri
            );
        }

        String path = destinationUri.substring("gs://".length());

        int separatorIndex = path.indexOf('/');

        if (separatorIndex <= 0 || separatorIndex == path.length() - 1) {
            throw new IOException(
                    "Invalid Cloud Storage URI: " + destinationUri
            );
        }

        String bucketName = path.substring(0, separatorIndex);
        String objectName = path.substring(separatorIndex + 1);

        BlobId blobId = BlobId.of(bucketName, objectName);

        ReadChannel readChannel = storage.reader(blobId);

        return Channels.newInputStream(readChannel);
    }

}