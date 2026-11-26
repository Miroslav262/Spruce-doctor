package services.earthengine;

import configuration.Configurator;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.FileInputStream;
import java.io.IOException;

public class EarthEngineAuthService {

    private static final String CLOUD_PLATFORM_SCOPE =
            "https://www.googleapis.com/auth/cloud-platform";

    private final GoogleCredentials credentials;

    public EarthEngineAuthService(
            Configurator configurator
    ) throws IOException {

        credentials = GoogleCredentials
                .fromStream(
                        new FileInputStream(
                                configurator.GOOGLE_APPLICATION_CREDENTIALS
                        )
                )
                .createScoped(CLOUD_PLATFORM_SCOPE);
    }

    public synchronized String getAccessToken()
            throws IOException {

        credentials.refreshIfExpired();

        AccessToken token = credentials.getAccessToken();

        if (token == null) {
            throw new IllegalStateException(
                    "Failed to obtain Google OAuth access token"
            );
        }

        return token.getTokenValue();
    }
}