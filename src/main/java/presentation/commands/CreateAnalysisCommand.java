
package presentation.commands;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import services.analysis.IAnalysisService;
import services.earthengine.model.AnalysisParameters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.UUID;

public class CreateAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;
    private final ObjectMapper objectMapper;

    public CreateAnalysisCommand(
            IAnalysisService analysisService
    ) {
        this.analysisService = analysisService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.toLowerCase().startsWith("application/json")) {

            writeError(
                    response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "UNSUPPORTED_MEDIA_TYPE",
                    "Content-Type must be application/json"
            );
            return;
        }
        String requestBody = new String(
                request.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        System.out.println("Request body:");
        System.out.println(requestBody);

        JsonNode json;

        try {
            json = objectMapper.readTree(requestBody);
        } catch (JsonProcessingException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_JSON",
                    "Request body contains invalid JSON"
            );
            return;
        }


        if (json == null || !json.isObject()) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_REQUEST",
                    "Request body must be a JSON object"
            );
            return;
        }

        try {
            String geoJson = getRequiredText(json, "geoJson");

            System.out.println("CREATE COMMAND GEOJSON:");
            System.out.println("Length: " + geoJson.length());
            System.out.println("Value: [" + geoJson + "]");


            LocalDate dateStart = LocalDate.parse(
                    getRequiredText(json, "dateStart")
            );

            LocalDate dateEnd = LocalDate.parse(
                    getRequiredText(json, "dateEnd")
            );

            JsonNode cloudNode = json.get("cloudMax");

            if (cloudNode == null || !cloudNode.isNumber()) {
                throw new IllegalArgumentException(
                        "Field 'cloudMax' must be a number"
                );
            }

            double cloudMax = cloudNode.asDouble();

            if (!Double.isFinite(cloudMax)) {
                throw new IllegalArgumentException(
                        "Field 'cloudMax' must be a finite number"
                );
            }

            AnalysisParameters parameters = new AnalysisParameters(
                    geoJson,
                    dateStart,
                    dateEnd,
                    cloudMax
            );

            System.out.println("Creating analysis...");
            UUID taskId = analysisService.createAnalysis(parameters);
            System.out.println("Analysis created successfully: " + taskId);

            response.setStatus(HttpServletResponse.SC_ACCEPTED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of(
                            "id", taskId.toString(),
                            "status", "PENDING"
                    )
            );

        } catch (DateTimeParseException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_DATE",
                    "Dates must use the yyyy-MM-dd format"
            );

        } catch (IllegalArgumentException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_PARAMETERS",
                    e.getMessage()
            );
        }
    }

    private String getRequiredText(JsonNode json, String field) {

        JsonNode node = json.get(field);

        if (node == null || !node.isTextual() ||
                node.asText().isBlank()) {

            throw new IllegalArgumentException(
                    "Field '" + field + "' is required"
            );
        }

        return node.asText();
    }

    private void writeError(
            HttpServletResponse response,
            int status,
            String error,
            String message
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getWriter(),
                Map.of(
                        "error", error,
                        "message", message
                )
        );
    }
}
