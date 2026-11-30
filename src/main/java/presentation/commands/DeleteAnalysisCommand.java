
package presentation.commands;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.IOException;
import java.sql.SQLException;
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
    ) throws SQLException, IOException {

        String id = IApiRouter.getPathParameters(request).get("id");

        UUID taskId;

        try {
            taskId = UUID.fromString(id);
        } catch (IllegalArgumentException | NullPointerException e) {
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

        try {
            analysisService.deleteAnalysis(taskId);

            response.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (IllegalStateException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    "ANALYSIS_IS_PROCESSING",
                    e.getMessage()
            );
        }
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

        response.getWriter().write("""
                {
                    "error": "%s",
                    "message": "%s"
                }
                """.formatted(error, message));
    }
}
