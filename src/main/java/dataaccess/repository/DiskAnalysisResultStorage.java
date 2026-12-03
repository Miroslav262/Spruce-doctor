
package dataaccess.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

public class DiskAnalysisResultStorage
        implements IAnalysisResultStorage {

    private static final Set<String> ALLOWED_INDEXES = Set.of(
            "NDVI",
            "NDMI",
            "PRI",
            "CIrededge"
    );

    private final Path storageDirectory;

    public DiskAnalysisResultStorage(Path storageDirectory)
            throws IOException {

        this.storageDirectory = storageDirectory
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(this.storageDirectory);
    }

    @Override
    public void save(
            UUID taskId,
            String indexName,
            InputStream inputStream
    ) throws IOException {

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "Input stream cannot be null"
            );
        }

        Path resultPath = getResultPath(taskId, indexName);

        Path temporaryPath = Files.createTempFile(
                storageDirectory,
                taskId + "_" + indexName + "_",
                ".tmp"
        );

        try {
            Files.copy(
                    inputStream,
                    temporaryPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            moveFile(temporaryPath, resultPath);

        } finally {
            Files.deleteIfExists(temporaryPath);
        }
    }

    @Override
    public InputStream open(
            UUID taskId,
            String indexName
    ) throws IOException {

        Path resultPath = getResultPath(taskId, indexName);

        if (!Files.isRegularFile(resultPath)
                || !Files.isReadable(resultPath)) {

            throw new IOException(
                    "Analysis result file not found: "
                            + taskId + ", index: " + indexName
            );
        }

        return Files.newInputStream(resultPath);
    }

    @Override
    public boolean exists(
            UUID taskId,
            String indexName
    ) {

        Path resultPath;

        try {
            resultPath = getResultPath(taskId, indexName);
        } catch (IllegalArgumentException e) {
            return false;
        }

        return Files.isRegularFile(resultPath)
                && Files.isReadable(resultPath);
    }

    @Override
    public void delete(
            UUID taskId,
            String indexName
    ) throws IOException {

        Files.deleteIfExists(
                getResultPath(taskId, indexName)
        );
    }

    @Override
    public void deleteAll(UUID taskId) throws IOException {

        for (String indexName : ALLOWED_INDEXES) {
            delete(taskId, indexName);
        }
    }

    private Path getResultPath(
            UUID taskId,
            String indexName
    ) {

        if (taskId == null) {
            throw new IllegalArgumentException(
                    "Task ID cannot be null"
            );
        }

        validateIndexName(indexName);

        String fileName = taskId + "_" + indexName + ".geotiff";

        return storageDirectory.resolve(fileName);
    }

    private void validateIndexName(String indexName) {

        if (indexName == null
                || !ALLOWED_INDEXES.contains(indexName)) {

            throw new IllegalArgumentException(
                    "Unsupported index: " + indexName
            );
        }
    }

    private void moveFile(
            Path source,
            Path target
    ) throws IOException {

        try {
            Files.move(
                    source,
                    target,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException e) {

            Files.move(
                    source,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
