
package presentation.commands;

import dataaccess.model.AnalysisTask;
import dataaccess.model.AnalysisStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presentation.dto.ApiResponseWriter;
import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class DownloadAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;

    public DownloadAnalysisCommand(IAnalysisService analysisService) {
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

        if (task.getStatus() != AnalysisStatus.COMPLETED) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    "ANALYSIS_NOT_COMPLETED",
                    "Analysis has not been completed yet"
            );
            return;
        }

        String resultPath = task.getResultPath();

        if (resultPath == null || resultPath.isBlank()) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    "RESULT_NOT_AVAILABLE",
                    "Analysis result has not been saved yet"
            );
            return;
        }

        Path file = Path.of(resultPath);

        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            ApiResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "RESULT_FILE_NOT_FOUND",
                    "Analysis result file was not found"
            );
            return;
        }

        response.setContentType("image/tiff");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"analysis-" + taskId + ".tif\""
        );
        response.setContentLengthLong(Files.size(file));

        try (InputStream inputStream = Files.newInputStream(file)) {
            inputStream.transferTo(response.getOutputStream());
        }
    }
}
