
package services.earthengine.expression;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import configuration.Configurator;
import services.earthengine.model.NdmiAnalysisParameters;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class EarthEngineExpressionBuilder implements IEarthEngineExpressionBuilder {

    private final Configurator configuration;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public EarthEngineExpressionBuilder(Configurator configuration) {
        this.configuration = configuration;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());
    }

    @Override
    public String buildNdmiExpression(NdmiAnalysisParameters parameters) throws Exception {
        return buildExpression(parameters, configuration.NDMI_BUILDER_URL);
    }

    @Override
    public String buildNdviExpression(NdmiAnalysisParameters parameters) throws Exception {
        return buildExpression(parameters, configuration.NDVI_BUILDER_URL);
    }
    @Override
    public String buildPriExpression(NdmiAnalysisParameters parameters) throws Exception {
        return buildExpression(parameters, configuration.PRI_BUILDER_URL);
    }
    @Override
    public String buildCiRedEdgeExpression(NdmiAnalysisParameters parameters) throws Exception {
        return buildExpression(parameters, configuration.CI_RED_EDGE_BUILDER_URL);
    }

    private String buildExpression(
            NdmiAnalysisParameters parameters,
            String builderUrl
    ) throws Exception {

        validateParameters(parameters);

        Map<String, Object> requestData = Map.of(
                "geoJson", parameters.getGeoJson(),
                "dateStart", parameters.getDateStart().toString(),
                "dateEnd", parameters.getDateEnd().toString(),
                "cloudMax", parameters.getCloudMax()
        );

        String requestBody =
                objectMapper.writeValueAsString(requestData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(builderUrl))
                .timeout(Duration.ofMinutes(2))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Expression Builder error: "
                            + response.body()
            );
        }

        return response.body();
    }

    private void validateParameters(
            NdmiAnalysisParameters parameters
    ) {

        if (parameters == null) {
            throw new IllegalArgumentException(
                    "Analysis parameters cannot be null"
            );
        }

        if (parameters.getGeoJson() == null
                || parameters.getGeoJson().isBlank()) {
            throw new IllegalArgumentException(
                    "GeoJSON cannot be empty"
            );
        }

        if (parameters.getDateStart() == null
                || parameters.getDateEnd() == null) {
            throw new IllegalArgumentException(
                    "Analysis dates cannot be null"
            );
        }

        if (parameters.getDateStart()
                .isAfter(parameters.getDateEnd())) {
            throw new IllegalArgumentException(
                    "Start date must not be after end date"
            );
        }

        if (!Double.isFinite(parameters.getCloudMax())
                || parameters.getCloudMax() < 0
                || parameters.getCloudMax() > 100) {
            throw new IllegalArgumentException(
                    "Cloud threshold must be between 0 and 100"
            );
        }
    }
}
