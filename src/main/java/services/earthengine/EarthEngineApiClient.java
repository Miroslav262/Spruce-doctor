package services.earthengine;

import configuration.Configurator;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class EarthEngineApiClient implements IEarthEngineApiClient{

    private final IEarthEngineAuthService authService;
    private final HttpClient httpClient;
    private final String baseUrl;

    public EarthEngineApiClient(
            IEarthEngineAuthService authService,
            Configurator configurator
    ) {
        this.authService = authService;
        this.baseUrl = configurator.EARTH_ENGINE_BASE_URL;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    public String get(String endpoint)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header(
                        "Authorization",
                        "Bearer " + authService.getAccessToken()
                )
                .header("Accept", "application/json")
                .GET()
                .build();

        return send(request);
    }

    public String post(String endpoint, String jsonBody)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header(
                        "Authorization",
                        "Bearer " + authService.getAccessToken()
                )
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(
                        HttpRequest.BodyPublishers.ofString(jsonBody)
                )
                .build();

        return send(request);
    }

    private String send(HttpRequest request)
            throws IOException, InterruptedException {

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {

            throw new IOException(
                    "Earth Engine API error. HTTP " +
                            response.statusCode() + ": " +
                            response.body()
            );
        }

        return response.body();
    }


    @Override
    public InputStream postBinary(
            String endpoint,
            String jsonBody
    ) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofMinutes(5))
                .header(
                        "Authorization",
                        "Bearer " + authService.getAccessToken()
                )
                .header("Content-Type", "application/json")
                .header("Accept", "image/tiff")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<InputStream> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofInputStream()
        );

        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {

            try (InputStream errorStream = response.body()) {
                String errorBody = new String(
                        errorStream.readAllBytes(),
                        java.nio.charset.StandardCharsets.UTF_8
                );

                throw new IOException(
                        "Earth Engine API error. HTTP "
                                + response.statusCode()
                                + ": "
                                + errorBody
                );
            }
        }

        return response.body();
    }

}