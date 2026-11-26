import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EarthEngineConnectionTest {

    public static void main(String[] args) {

        try {

            String token = EarthEngineAuth.getAccessToken();

            System.out.println("OAuth authorization successful!");

            HttpClient client = HttpClient.newHttpClient();

            String url =
                    "https://earthengine.googleapis.com/v1beta/"
                            + "projects/earthengine-public/assets/LANDSAT";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + token)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println(
                    "HTTP Status: " + response.statusCode()
            );

            System.out.println("Response:");

            System.out.println(response.body());

            if (response.statusCode() == 200) {
                System.out.println(
                        "Google Earth Engine connection successful!"
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Google Earth Engine connection failed!"
            );

            e.printStackTrace();
        }
    }
}
