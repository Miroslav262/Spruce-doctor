
package presentation.commands;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presentation.dto.ApiResponseWriter;
import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class DeleteAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;

    public DeleteAnalysisCommand(IAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        Map<String, String> parameters =
                IApiRouter.getPathParameters(request);

        UUID taskId;

        try {
            taskId = UUID.fromString(parameters.get("id"));
        } catch (IllegalArgumentException | NullPointerException e) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_ANALYSIS_ID",
                    "Analysis ID must be a valid UUID"
            );
            return;
        }

        Optional<?> task = analysisService.getAnalysis(taskId);

        if (task.isEmpty()) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "ANALYSIS_NOT_FOUND",
                    "Analysis task not found"
            );
            return;
        }

        analysisService.deleteAnalysis(taskId);

        response.setStatus(
                HttpServletResponse.SC_NO_CONTENT
        );
    }
}
