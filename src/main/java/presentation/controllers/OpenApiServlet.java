package presentation.controllers;

import configuration.OpenApiConfiguration;
import io.swagger.v3.core.util.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/docs.json")
public class OpenApiServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Json.mapper().writeValue(
                response.getOutputStream(),
                OpenApiConfiguration.create()
        );
    }
}