/*
package presentation.servlets;

import dataaccess.model.Analysis;
import services.AnalysisService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;

@WebServlet("/api/analysis")
@MultipartConfig(
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class AnalysisServlet extends HttpServlet {

    private AnalysisService analysisService;

    @Override
    public void init() {
        analysisService =
                (AnalysisService) getServletContext()
                        .getAttribute("analysisService");
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException, ServletException {

        Part file = request.getPart("file");

        if (file == null) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Файл не загружен"
            );
            return;
        }

        try (InputStream input = file.getInputStream()) {

            Analysis analysis =
                    analysisService.createAnalysis(input);

            response.setStatus(
                    HttpServletResponse.SC_ACCEPTED
            );

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write("""
                {
                    "analysisId": "%s",
                    "status": "%s"
                }
                """.formatted(
                    analysis.getId(),
                    analysis.getStatus()
            ));

        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Не удалось запустить анализ"
            );
        }
    }
}

 */