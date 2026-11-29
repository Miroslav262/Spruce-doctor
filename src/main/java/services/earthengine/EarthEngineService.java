package services.earthengine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import configuration.Configurator;
import dataaccess.model.EarthEngineOperationStatus;
import services.earthengine.expression.IEarthEngineExpressionBuilder;
import services.earthengine.model.NdmiAnalysisParameters;

import java.io.IOException;
import java.io.InputStream;

public class EarthEngineService implements IEarthEngineService{

    private final IEarthEngineApiClient apiClient;
    private final IEarthEngineExpressionBuilder expressionBuilder;
    private final ObjectMapper objectMapper;
    private final Configurator configurator;

    public EarthEngineService(
            IEarthEngineApiClient apiClient,
            IEarthEngineExpressionBuilder expressionBuilder,
            Configurator configurator
    ) {
        this.apiClient = apiClient;
        this.expressionBuilder = expressionBuilder;
        this.configurator = configurator;
        this.objectMapper = new ObjectMapper();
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
    public InputStream downloadResult(String requestBody)
            throws IOException, InterruptedException {

        return apiClient.postBinary(
                "/projects/" + configurator.GOOGLE_CLOUD_PROJECT_ID + "/image:computePixels",
                requestBody
        );
    }


    @Override
    public InputStream computeNdmi(
            NdmiAnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildNdmiExpression(parameters);

        return computeIndex(expressionJson, "NDMI");
    }

    @Override
    public InputStream computeNdvi(
            NdmiAnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildNdviExpression(parameters);

        return computeIndex(expressionJson, "NDVI");
    }

    private InputStream computeIndex(
            String expressionJson,
            String indexName
    ) throws Exception {

        JsonNode expression = objectMapper.readTree(expressionJson);

        ObjectNode requestBody = objectMapper.createObjectNode();

        requestBody.set("expression", expression);

        requestBody.put("fileFormat", "GEO_TIFF");

        requestBody.putArray("bandIds")
                .add(indexName);

        requestBody.set("grid", buildTestGrid());

        String jsonBody =
                objectMapper.writeValueAsString(requestBody);

        String endpoint =
                "/projects/" + configurator.GOOGLE_CLOUD_PROJECT_ID
                        + "/image:computePixels";

        return apiClient.postBinary(endpoint, jsonBody);
    }

    private ObjectNode buildTestGrid() {

        ObjectNode grid = objectMapper.createObjectNode();

        ObjectNode dimensions = grid.putObject("dimensions");

        dimensions.put("width", 1981);
        dimensions.put("height", 2234);

        ObjectNode transform =
                grid.putObject("affineTransform");

        transform.put("scaleX", 20);
        transform.put("shearX", 0);
        transform.put("translateX", 500000);

        transform.put("shearY", 0);
        transform.put("scaleY", -20);
        transform.put("translateY", 5994820);

        grid.put("crsCode", "EPSG:32635");

        return grid;
    }

}