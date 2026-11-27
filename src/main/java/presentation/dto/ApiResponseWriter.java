package presentation.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public final class ApiResponseWriter {

    private static final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    private ApiResponseWriter() {
    }

    public static void write(
            HttpServletResponse response,
            int status,
            Object body
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getOutputStream(),
                body
        );
    }

    public static void writeError(
            HttpServletResponse response,
            int status,
            String error,
            String message
    ) throws IOException {

        write(
                response,
                status,
                Map.of(
                        "error", error,
                        "message", message
                )
        );
    }
}
