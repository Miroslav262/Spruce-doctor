package services.earthengine;

import java.io.IOException;
import java.io.InputStream;

public interface IEarthEngineApiClient {
    public String get(String endpoint) throws IOException, InterruptedException;

    public String post(String endpoint, String jsonBody) throws IOException, InterruptedException;
    public InputStream postBinary(String endpoint, String jsonBody)
            throws IOException, InterruptedException;
}
