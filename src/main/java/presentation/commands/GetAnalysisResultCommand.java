
package presentation.commands;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import presentation.routing.IApiRouter;
import services.analysis.IAnalysisService;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class GetAnalysisResultCommand implements ICommand {

    private static final Set<String> ALLOWED_INDEXES = Set.of(
            "NDVI", "NDMI", "PRI", "CIrededge"
    );

    private final IAnalysisService analysisService;

    public GetAnalysisResultCommand(IAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        Map<String, String> pathParameters =
                IApiRouter.getPathParameters(request);

        UUID taskId;

        try {
            taskId = UUID.fromString(pathParameters.get("id"));
        } catch (IllegalArgumentException | NullPointerException e) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_ID",
                    "Analysis ID must be a valid UUID"
            );
            return;
        }

        String indexName = pathParameters.get("index");

        if (indexName == null || !ALLOWED_INDEXES.contains(indexName)) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_INDEX",
                    "Unsupported analysis index"
            );
            return;
        }

        Optional<InputStream> optionalResult =
                analysisService.getAnalysisResult(taskId, indexName);

        if (optionalResult.isEmpty()) {
            writeError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "RESULT_NOT_FOUND",
                    "Analysis result was not found"
            );
            return;
        }

        String fileName = taskId + "_" + indexName + ".geotiff";

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("image/geotiff");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + "\""
        );

        try (InputStream input = optionalResult.get()) {
            input.transferTo(response.getOutputStream());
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
