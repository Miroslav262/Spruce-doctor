package services.earthengine;

import java.io.IOException;

public interface IEarthEngineAuthService {
    String getAccessToken() throws IOException;
}
