
package presentation.commands;

import dataaccess.model.AnalysisTask;
import dataaccess.model.AnalysisStatus;
import dataaccess.repository.IAnalysisResultStorage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presentation.dto.ApiResponseWriter;
import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class DownloadAnalysisCommand implements ICommand {

    private final IAnalysisService analysisService;
    private final IAnalysisResultStorage resultStorage;

    public DownloadAnalysisCommand(
            IAnalysisService analysisService,
            IAnalysisResultStorage resultStorage
    ) {
        this.analysisService = analysisService;
        this.resultStorage = resultStorage;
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

        if (!resultStorage.exists(taskId)) {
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

        try (InputStream inputStream = resultStorage.open(taskId)) {
            inputStream.transferTo(response.getOutputStream());
        }
    }
}
