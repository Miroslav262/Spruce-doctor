package services.earthengine;

import java.io.IOException;
import java.io.InputStream;

public interface IEarthEngineApiClient {
    String get(String endpoint) throws IOException, InterruptedException;

    InputStream postBinary(String endpoint, String jsonBody)
            throws IOException, InterruptedException;
}
