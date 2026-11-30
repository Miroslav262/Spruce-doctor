package dataaccess.repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public interface IAnalysisResultStorage {

    void save(
            UUID taskId,
            String indexName,
            InputStream inputStream
    ) throws IOException;

    InputStream open(
            UUID taskId,
            String indexName
    ) throws IOException;

    boolean exists(
            UUID taskId,
            String indexName
    );

    void delete(
            UUID taskId,
            String indexName
    ) throws IOException;

    void deleteAll(UUID taskId) throws IOException;
}