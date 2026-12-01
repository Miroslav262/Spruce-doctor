package presentation.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dataaccess.model.AnalysisPage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import services.analysis.IAnalysisService;

import java.io.IOException;

public class GetAnalysesCommand implements ICommand {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final IAnalysisService analysisService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public GetAnalysesCommand(
            IAnalysisService analysisService
    ) {
        this.analysisService = analysisService;
    }

    @Override
    public void execute(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        response.setContentType("application/json");

        int page;
        int pageSize;

        try {
            page = parseParameter(
                    request.getParameter("page"),
                    DEFAULT_PAGE
            );

            pageSize = parseParameter(
                    request.getParameter("pageSize"),
                    DEFAULT_PAGE_SIZE
            );

        } catch (NumberFormatException e) {
            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_PAGINATION_PARAMETERS",
                    "Page and pageSize must be integers"
            );
            return;
        }

        try {
            AnalysisPage result = analysisService.getAnalyses(
                    page,
                    pageSize
            );

            response.setStatus(HttpServletResponse.SC_OK);

            response.getWriter().write(
                    objectMapper.writeValueAsString(result)
            );

        } catch (IllegalArgumentException e) {
            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_PAGINATION_PARAMETERS",
                    e.getMessage()
            );
        }
    }

    private int parseParameter(
            String value,
            int defaultValue
    ) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return Integer.parseInt(value);
    }

    private void sendError(
            HttpServletResponse response,
            int status,
            String error,
            String message
    ) throws IOException {

        response.setStatus(status);

        response.getWriter().write(
                objectMapper.writeValueAsString(
                        new ErrorResponse(error, message)
                )
        );
    }

    private record ErrorResponse(
            String error,
            String message
    ) {
    }
}