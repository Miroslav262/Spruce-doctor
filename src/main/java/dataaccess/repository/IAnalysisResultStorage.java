package dataaccess.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.UUID;

public interface IAnalysisResultStorage {

    Path save(UUID analysisId, InputStream inputStream) throws IOException;

    InputStream open(UUID analysisId) throws IOException;

    boolean exists(UUID analysisId);

    void delete(UUID analysisId) throws IOException;
}