
package presentation.commands;

import dataaccess.model.AnalysisTask;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presentation.dto.ApiResponseWriter;
import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class GetAnalysisStatusCommand implements ICommand {

    private final IAnalysisService analysisService;

    public GetAnalysisStatusCommand(IAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        Map<String, String> parameters =
                IApiRouter.getPathParameters(request);

        String id = parameters.get("id");

        UUID taskId;

        try {
            taskId = UUID.fromString(id);
        } catch (IllegalArgumentException | NullPointerException e) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_ANALYSIS_ID",
                    "Analysis ID must be a valid UUID"
            );
            return;
        }

        Optional<AnalysisTask> optionalTask =
                analysisService.getAnalysis(taskId);

        if (optionalTask.isEmpty()) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "ANALYSIS_NOT_FOUND",
                    "Analysis task not found"
            );
            return;
        }

        AnalysisTask task = optionalTask.get();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", task.getId());
        result.put("status", task.getStatus());
        result.put("errorMessage", task.getErrorMessage());
        result.put("createdAt", task.getCreatedAt());
        result.put("updatedAt", task.getUpdatedAt());

        result.put(
                "resultAvailable",
                task.getStatus().name().equals("COMPLETED")
                        && task.getResultPath() != null
        );

        ApiResponseWriter.write(
                response,
                HttpServletResponse.SC_OK,
                result
        );
    }
}
