package presentation.controllers;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/docs")
public class OpenApiUIServlet extends HttpServlet {

    private static final String SWAGGER_UI_VERSION = "5.17.14";

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();

        String html = """
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Spruce Doctor API</title>

                    <link rel="stylesheet"
                          href="%s/webjars/swagger-ui/%s/swagger-ui.css">
                </head>
                <body>

                <div id="swagger-ui"></div>

                <script src="%s/webjars/swagger-ui/%s/swagger-ui-bundle.js"></script>
                <script src="%s/webjars/swagger-ui/%s/swagger-ui-standalone-preset.js"></script>

                <script>
                    SwaggerUIBundle({
                        url: "%s/api/docs.json",
                        dom_id: '#swagger-ui',
                        presets: [
                            SwaggerUIBundle.presets.apis,
                            SwaggerUIStandalonePreset
                        ],
                        layout: "StandaloneLayout"
                    });
                </script>

                </body>
                </html>
                """.formatted(
                contextPath, SWAGGER_UI_VERSION,
                contextPath, SWAGGER_UI_VERSION,
                contextPath, SWAGGER_UI_VERSION,
                contextPath
        );

        response.getWriter().write(html);
    }
}
