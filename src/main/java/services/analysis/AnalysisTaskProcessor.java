
package services.analysis;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.repository.IAnalysisTaskRepository;
import dataaccess.repository.IAnalysisResultRepository;
import dataaccess.repository.IAnalysisResultStorage;
import services.earthengine.IEarthEngineService;
import services.earthengine.model.AnalysisParameters;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnalysisTaskProcessor implements IAnalysisTaskProcessor {

    private final IAnalysisTaskRepository taskRepository;
    private final IAnalysisResultRepository resultRepository;
    private final IAnalysisResultStorage resultStorage;
    private final IEarthEngineService earthEngineService;

    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    public AnalysisTaskProcessor(
            IAnalysisTaskRepository taskRepository,
            IAnalysisResultRepository resultRepository,
            IAnalysisResultStorage resultStorage,
            IEarthEngineService earthEngineService
    ) {
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.resultStorage = resultStorage;
        this.earthEngineService = earthEngineService;
    }

    @Override
    public void submit(UUID taskId) {
        executor.submit(() -> process(taskId));
    }

    private void process(UUID taskId) {

        try {
            AnalysisTask task = taskRepository.findById(taskId)
                    .orElse(null);

            if (task == null) {
                System.err.println(
                        "Analysis task not found: " + taskId
                );
                return;
            }

            if (task.getStatus() != AnalysisStatus.PENDING) {
                return;
            }

            taskRepository.updateStatus(
                    taskId,
                    AnalysisStatus.PROCESSING,
                    null
            );

            System.out.println(
                    "Starting analysis task: " + taskId
            );

            AnalysisParameters parameters =
                    new AnalysisParameters(
                            task.getGeoJson(),
                            task.getDateStart(),
                            task.getDateEnd(),
                            task.getCloudMax()
                    );

            computeAndSave(
                    taskId,
                    "NDVI",
                    earthEngineService.computeNdvi(parameters)
            );

            computeAndSave(
                    taskId,
                    "NDMI",
                    earthEngineService.computeNdmi(parameters)
            );

            computeAndSave(
                    taskId,
                    "PRI",
                    earthEngineService.computePri(parameters)
            );

            computeAndSave(
                    taskId,
                    "CIrededge",
                    earthEngineService.computeCiRedEdge(parameters)
            );

            taskRepository.updateStatus(
                    taskId,
                    AnalysisStatus.COMPLETED,
                    null
            );

            System.out.println(
                    "Analysis task completed: " + taskId
            );

        } catch (Exception e) {
            handleFailure(taskId, e);
        }
    }

    private void computeAndSave(
            UUID taskId,
            String indexName,
            InputStream inputStream
    ) throws Exception {

        if (inputStream == null) {
            throw new IllegalStateException(
                    "Earth Engine returned null stream for " + indexName
            );
        }

        try (InputStream input = inputStream) {

            resultStorage.save(
                    taskId,
                    indexName,
                    input
            );
        }

        String fileName = taskId + "_" + indexName + ".tif";

        resultRepository.save(
                taskId,
                indexName,
                fileName
        );

        System.out.println(
                "Saved analysis result: " + fileName
        );
    }

    private void handleFailure(
            UUID taskId,
            Exception exception
    ) {

        System.err.println(
                "Analysis task failed: " + taskId
        );

        exception.printStackTrace();

        try {
            resultStorage.deleteAll(taskId);
        } catch (Exception cleanupException) {
            exception.addSuppressed(cleanupException);
        }

        try {
            resultRepository.deleteByTaskId(taskId);
        } catch (Exception cleanupException) {
            exception.addSuppressed(cleanupException);
        }

        try {
            taskRepository.updateStatus(
                    taskId,
                    AnalysisStatus.FAILED,
                    exception.getMessage()
            );
        } catch (Exception statusException) {
            exception.addSuppressed(statusException);
        }
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}
