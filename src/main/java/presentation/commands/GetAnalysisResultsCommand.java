
package presentation.commands;

import com.fasterxml.jackson.databind.ObjectMapper;

import dataaccess.model.AnalysisResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GetAnalysisResultsCommand implements ICommand {

    private final IAnalysisService analysisService;
    private final ObjectMapper objectMapper;

    public GetAnalysisResultsCommand(
            IAnalysisService analysisService
    ) {
        this.analysisService = analysisService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        String id = IApiRouter.getPathParameters(request).get("id");

        UUID taskId;

        try {
            if (id == null) {
                throw new IllegalArgumentException();
            }

            taskId = UUID.fromString(id);

        } catch (IllegalArgumentException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_ID",
                    "Analysis ID must be a valid UUID"
            );
            return;
        }

        if (analysisService.getAnalysis(taskId).isEmpty()) {
            writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "ANALYSIS_NOT_FOUND",
                    "Analysis with the specified ID was not found"
            );
            return;
        }

        List<AnalysisResult> analysisResults =
                analysisService.getAnalysisResults(taskId);

        List<Map<String, Object>> results = new ArrayList<>();

        for (AnalysisResult result : analysisResults) {

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("id", result.getId());
            item.put("indexName", result.getIndexName());
            item.put("fileName", result.getFileName());
            item.put("createdAt", result.getCreatedAt().toString());

            results.add(item);
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), results);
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
