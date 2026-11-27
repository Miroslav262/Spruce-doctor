package services.earthengine;

import java.io.IOException;

public interface IEarthEngineAuthService {
    public String getAccessToken() throws IOException;
}
