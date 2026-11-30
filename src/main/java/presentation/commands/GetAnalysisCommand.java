
package presentation.commands;

import com.fasterxml.jackson.databind.ObjectMapper;

import dataaccess.model.AnalysisTask;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class GetAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;
    private final ObjectMapper objectMapper;

    public GetAnalysisCommand(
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

        Optional<AnalysisTask> optionalTask =
                analysisService.getAnalysis(taskId);

        if (optionalTask.isEmpty()) {
            writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "ANALYSIS_NOT_FOUND",
                    "Analysis with the specified ID was not found"
            );
            return;
        }

        AnalysisTask task = optionalTask.get();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", task.getId().toString());
        result.put("status", task.getStatus().name());
        result.put("dateStart", task.getDateStart().toString());
        result.put("dateEnd", task.getDateEnd().toString());
        result.put("cloudMax", task.getCloudMax());
        result.put("errorMessage", task.getErrorMessage());
        result.put("createdAt", task.getCreatedAt().toString());
        result.put("updatedAt", task.getUpdatedAt().toString());

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), result);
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
