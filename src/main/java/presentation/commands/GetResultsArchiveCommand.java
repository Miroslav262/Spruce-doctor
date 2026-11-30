
package presentation.commands;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;

import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public class GetResultsArchiveCommand implements ICommand {

    private final IAnalysisService analysisService;

    public GetResultsArchiveCommand(IAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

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

        // Проверяем существование задачи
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

        // Проверяем завершение анализа
        if (task.getStatus() != AnalysisStatus.COMPLETED) {
            writeError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    "ANALYSIS_NOT_COMPLETED",
                    "Results archive is available only after analysis completion"
            );
            return;
        }

        // Проверяем наличие результатов
        if (analysisService.getAnalysisResults(taskId).isEmpty()) {
            writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "RESULTS_NOT_FOUND",
                    "No analysis results are available"
            );
            return;
        }

        String fileName = taskId + "_results.zip";

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/zip");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + "\""
        );

        analysisService.writeResultsArchive(
                taskId,
                response.getOutputStream()
        );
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
