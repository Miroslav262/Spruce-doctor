package dataaccess.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.UUID;

public interface FileRepository {

    Path saveInput(UUID analysisId, InputStream input)
            throws IOException;

    Path saveResult(UUID analysisId, InputStream input)
            throws IOException;

    InputStream getResult(UUID analysisId)
            throws IOException;

    boolean resultExists(UUID analysisId);
}