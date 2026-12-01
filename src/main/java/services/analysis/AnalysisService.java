
package services.analysis;

import configuration.Configurator;
import dataaccess.model.AnalysisPage;
import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.model.AnalysisResult;

import dataaccess.repository.IAnalysisTaskRepository;
import dataaccess.repository.IAnalysisResultRepository;
import dataaccess.repository.IAnalysisResultStorage;

import services.earthengine.model.AnalysisParameters;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.sql.SQLException;

import java.time.OffsetDateTime;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class AnalysisService implements IAnalysisService {

    private final IAnalysisTaskRepository taskRepository;
    private final IAnalysisResultRepository resultRepository;
    private final IAnalysisResultStorage resultStorage;

    private final IGeoJsonValidationService validationService;
    private final IAnalysisTaskProcessor processor;

    private final Configurator configurator;

    public AnalysisService(
            IAnalysisTaskRepository taskRepository,
            IAnalysisResultRepository resultRepository,
            IAnalysisResultStorage resultStorage,
            IGeoJsonValidationService validationService,
            IAnalysisTaskProcessor processor,
            Configurator configurator
    ) {
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.resultStorage = resultStorage;
        this.validationService = validationService;
        this.processor = processor;
        this.configurator = configurator;
    }

    @Override
    public UUID createAnalysis(
            AnalysisParameters parameters
    ) throws Exception {

        if (parameters == null) {
            throw new IllegalArgumentException(
                    "Analysis parameters cannot be null"
            );
        }

        validationService.validate(parameters.getGeoJson());

        if (parameters.getDateStart() == null
                || parameters.getDateEnd() == null
                || parameters.getDateStart().isAfter(
                parameters.getDateEnd()
        )) {

            throw new IllegalArgumentException(
                    "Invalid analysis date range"
            );
        }

        if (parameters.getCloudMax() < 0
                || parameters.getCloudMax() > 100) {

            throw new IllegalArgumentException(
                    "Cloud percentage must be between 0 and 100"
            );
        }

        UUID taskId = UUID.randomUUID();

        OffsetDateTime now = OffsetDateTime.now();

        AnalysisTask task = new AnalysisTask(
                taskId,
                parameters.getGeoJson(),
                parameters.getDateStart(),
                parameters.getDateEnd(),
                parameters.getCloudMax(),
                AnalysisStatus.PENDING,
                null,
                now,
                now
        );

        System.out.println("Saving analysis task: " + taskId);

        taskRepository.save(task);

        System.out.println("Analysis task saved successfully: " + taskId);
        try {
            processor.submit(taskId);

        } catch (RuntimeException e) {

            try {
                taskRepository.updateStatus(
                        taskId,
                        AnalysisStatus.FAILED,
                        "Failed to submit analysis: " + e.getMessage()
                );
            } catch (SQLException updateException) {
                e.addSuppressed(updateException);
            }

            throw e;
        }

        return taskId;
    }

    @Override
    public Optional<AnalysisTask> getAnalysis(
            UUID id
    ) throws SQLException {

        return taskRepository.findById(id);
    }

    @Override
    public List<AnalysisResult> getAnalysisResults(
            UUID taskId
    ) throws SQLException {

        requireTaskExists(taskId);

        return resultRepository.findByTaskId(taskId);
    }

    @Override
    public Optional<InputStream> getAnalysisResult(
            UUID taskId,
            String indexName
    ) throws SQLException, IOException {

        requireTaskExists(taskId);

        Optional<AnalysisResult> result =
                resultRepository.findByTaskIdAndIndex(
                        taskId,
                        indexName
                );

        if (result.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                resultStorage.open(taskId, indexName)
        );
    }

    @Override
    public void writeResultsArchive(
            UUID taskId,
            OutputStream outputStream
    ) throws Exception {

        requireTaskExists(taskId);

        if (outputStream == null) {
            throw new IllegalArgumentException(
                    "Output stream cannot be null"
            );
        }

        List<AnalysisResult> results =
                resultRepository.findByTaskId(taskId);

        if (results.isEmpty()) {
            throw new IllegalStateException(
                    "Analysis results are not available"
            );
        }

        ZipOutputStream zipOutputStream =
                new ZipOutputStream(outputStream);

        for (AnalysisResult result : results) {

            String indexName = result.getIndexName();

            try (InputStream input =
                         resultStorage.open(taskId, indexName)) {

                ZipEntry entry = new ZipEntry(
                        result.getFileName()
                );

                zipOutputStream.putNextEntry(entry);

                input.transferTo(zipOutputStream);

                zipOutputStream.closeEntry();
            }
        }

        zipOutputStream.finish();
        zipOutputStream.flush();
    }

    @Override
    public void deleteAnalysis(
            UUID id
    ) throws SQLException, IOException {

        Optional<AnalysisTask> optionalTask =
                taskRepository.findById(id);

        if (optionalTask.isEmpty()) {
            return;
        }

        AnalysisTask task = optionalTask.get();

        if (task.getStatus() == AnalysisStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Cannot delete an analysis while it is processing"
            );
        }

        resultStorage.deleteAll(id);

        resultRepository.deleteByTaskId(id);

        taskRepository.delete(id);
    }
    private AnalysisTask requireTaskExists(
            UUID taskId
    ) throws SQLException {

        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Analysis task not found: " + taskId
                        )
                );
    }

    @Override
    public AnalysisPage getAnalyses(
            int page,
            int pageSize
    ) throws Exception {

        if (page < 1) {
            throw new IllegalArgumentException(
                    "Page must be greater than zero"
            );
        }

        if (pageSize < 1 || pageSize > configurator.MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and "
                            + configurator.MAX_PAGE_SIZE
            );
        }

        List<AnalysisTask> tasks = taskRepository.findPage(
                page,
                pageSize
        );

        long totalItems = taskRepository.count();

        long totalPages = totalItems / pageSize;

        if (totalItems % pageSize != 0) {
            totalPages++;
        }

        return new AnalysisPage(
                tasks,
                page,
                pageSize,
                totalItems,
                totalPages
        );
    }
}
