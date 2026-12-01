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

    public final String NDMI_BUILDER_URL =
            System.getenv("NDMI_BUILDER_URL");

    public final String NDVI_BUILDER_URL =
            System.getenv("NDVI_BUILDER_URL");

    public final String PRI_BUILDER_URL =
            System.getenv("PRI_BUILDER_URL");

    public final String CI_RED_EDGE_BUILDER_URL =
            System.getenv("CI_RED_EDGE_BUILDER_URL");

    public final String DB_URL =
            System.getenv("DB_URL");
    public final String DB_USERNAME =
            System.getenv("DB_USERNAME");
    public final String DB_PASSWORD =
            System.getenv("DB_PASSWORD");

    public final int MAX_PAGE_SIZE =
            Integer.parseInt(System.getenv("MAX_PAGE_SIZE"));



    public final int MAX_GEOJSON_SIZE = 50 * 1024 * 1024;

}