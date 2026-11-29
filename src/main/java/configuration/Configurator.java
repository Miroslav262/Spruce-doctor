package configuration;

public class Configurator {
    public Configurator() {}

    public final String GOOGLE_CLOUD_PROJECT_ID =
            System.getenv("GOOGLE_CLOUD_PROJECT_ID");

    public final String GOOGLE_APPLICATION_CREDENTIALS =
            System.getenv("GOOGLE_APPLICATION_CREDENTIALS");

    public final String EARTH_ENGINE_BASE_URL =
            System.getenv("EARTH_ENGINE_BASE_URL");
    public final String CLOUD_PLATFORM_SCOPE =
            System.getenv("CLOUD_PLATFORM_SCOPE");
    public final String ANALYSIS_STORAGE_PATH =
            System.getenv("ANALYSIS_STORAGE_PATH");

    public final String NDMI_BUILDER_URL = "http://127.0.0.1:3001/ndmi";
    public final String NDVI_BUILDER_URL = "http://127.0.0.1:3001/ndvi";
    public final String PRI_BUILDER_URL = "http://127.0.0.1:3001/pri";
    public final String CI_RED_EDGE_BUILDER_URL = "http://127.0.0.1:3001/ci-red-edge";

    public final int MAX_GEOJSON_SIZE = 50 * 1024 * 1024;

}