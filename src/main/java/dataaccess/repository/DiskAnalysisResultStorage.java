package dataaccess.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class DiskAnalysisResultStorage implements IAnalysisResultStorage {

    private final Path storageDirectory;

    public DiskAnalysisResultStorage(Path storageDirectory) throws IOException {
        this.storageDirectory = storageDirectory
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(this.storageDirectory);
    }

    @Override
    public Path save(UUID analysisId, InputStream inputStream)
            throws IOException {

        Path resultPath = getResultPath(analysisId);

        Path temporaryPath = Files.createTempFile(
                storageDirectory,
                analysisId.toString(),
                ".tmp"
        );

        try {
            Files.copy(
                    inputStream,
                    temporaryPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            try {
                Files.move(
                        temporaryPath,
                        resultPath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporaryPath,
                        resultPath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return resultPath;

        } finally {
            Files.deleteIfExists(temporaryPath);
        }
    }

    @Override
    public InputStream open(UUID analysisId) throws IOException {
        Path resultPath = getResultPath(analysisId);

        if (!Files.isRegularFile(resultPath) || !Files.isReadable(resultPath)) {
            throw new IOException("Analysis result file not found: " + analysisId);
        }

        return Files.newInputStream(resultPath);
    }

    @Override
    public boolean exists(UUID analysisId) {
        Path resultPath = getResultPath(analysisId);

        return Files.isRegularFile(resultPath)
                && Files.isReadable(resultPath);
    }

    @Override
    public void delete(UUID analysisId) throws IOException {
        Files.deleteIfExists(getResultPath(analysisId));
    }

    private Path getResultPath(UUID analysisId) {
        return storageDirectory
                .resolve(analysisId + ".tif")
                .normalize();
    }
}
