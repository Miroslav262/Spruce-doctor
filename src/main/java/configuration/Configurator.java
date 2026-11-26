package configuration;

public class Configurator {
    public Configurator() {
        System.out.println(
                "GOOGLE_APPLICATION_CREDENTIALS = "
                        + System.getenv("GOOGLE_APPLICATION_CREDENTIALS")
        );
    }

    public final String GOOGLE_CLOUD_PROJECT_ID =
            System.getenv("GOOGLE_CLOUD_PROJECT_ID");

    public final String GOOGLE_APPLICATION_CREDENTIALS =
            System.getenv("GOOGLE_APPLICATION_CREDENTIALS");

    public final String EARTH_ENGINE_BASE_URL =
            "https://earthengine.googleapis.com/v1";
}