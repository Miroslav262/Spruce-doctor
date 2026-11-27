
package presentation.commands;

import configuration.Configurator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presentation.dto.ApiResponseWriter;
import services.analysis.IAnalysisService;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

public class CreateAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;
    private final Configurator configurator;

    public CreateAnalysisCommand(IAnalysisService analysisService, Configurator configurator) {
        this.analysisService = analysisService;
        this.configurator = configurator;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        String contentType = request.getContentType();

        if (contentType == null ||
                !(contentType.startsWith("application/geo+json")
                        || contentType.startsWith("application/json"))) {

            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "UNSUPPORTED_MEDIA_TYPE",
                    "Content-Type must be application/geo+json or application/json"
            );
            return;
        }

        byte[] body = request.getInputStream()
                .readNBytes(configurator.MAX_GEOJSON_SIZE + 1);

        if (body.length > configurator.MAX_GEOJSON_SIZE) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "PAYLOAD_TOO_LARGE",
                    "GeoJSON file exceeds the maximum allowed size of 10 MB"
            );
            return;
        }

        String geoJson = new String(
                body,
                StandardCharsets.UTF_8
        );

        if (geoJson.isBlank()) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "EMPTY_GEOJSON",
                    "GeoJSON request body cannot be empty"
            );
            return;
        }

        UUID taskId;

        try {
            taskId = analysisService.createAnalysis(geoJson);
        } catch (IllegalArgumentException e) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_GEOJSON",
                    e.getMessage()
            );
            return;
        }

        response.setHeader(
                "Location",
                request.getContextPath()
                        + "/api/analysis/"
                        + taskId
        );

        ApiResponseWriter.write(
                response,
                HttpServletResponse.SC_ACCEPTED,
                Map.of(
                        "id", taskId,
                        "status", "PENDING",
                        "message", "Analysis task successfully created"
                )
        );
    }
}
