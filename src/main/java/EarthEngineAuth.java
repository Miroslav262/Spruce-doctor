import com.google.auth.oauth2.GoogleCredentials;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class EarthEngineAuth {

    private static final String SCOPE =
            "https://www.googleapis.com/auth/cloud-platform";

    private static GoogleCredentials credentials;

    private EarthEngineAuth() {
    }

    public static synchronized String getAccessToken()
            throws IOException {

        if (credentials == null) {

            String keyPath = System.getenv(
                    "GOOGLE_APPLICATION_CREDENTIALS"
            );

            if (keyPath == null || keyPath.isBlank()) {
                throw new IllegalStateException(
                        "Environment variable " +
                                "GOOGLE_APPLICATION_CREDENTIALS is not set"
                );
            }

            Path credentialsPath = Path.of(keyPath);

            if (!Files.exists(credentialsPath)) {
                throw new IOException(
                        "Credentials file not found: " + keyPath
                );
            }

            try (var inputStream =
                         Files.newInputStream(credentialsPath)) {

                credentials = GoogleCredentials
                        .fromStream(inputStream)
                        .createScoped(List.of(SCOPE));
            }
        }

        credentials.refreshIfExpired();

        return credentials.getAccessToken().getTokenValue();
    }
}
