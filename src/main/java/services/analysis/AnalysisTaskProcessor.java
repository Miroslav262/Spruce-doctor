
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class AnalysisTaskProcessor implements IAnalysisTaskProcessor {

    private final IAnalysisTaskRepository taskRepository;
    private final IAnalysisResultRepository resultRepository;
    private final IAnalysisResultStorage resultStorage;
    private final IEarthEngineService earthEngineService;

    private final ExecutorService taskExecutor =
            Executors.newFixedThreadPool(2);

    private final ExecutorService indexExecutor =
            Executors.newFixedThreadPool(4);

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
        taskExecutor.submit(() -> process(taskId));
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
            System.out.println("PROCESSOR GEOJSON:");
            System.out.println("Length: " +
                    (task.getGeoJson() == null ? "null" : task.getGeoJson().length()));
            System.out.println("Value: [" + task.getGeoJson() + "]");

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

            CompletableFuture<Void> ndviFuture =
                    computeAsync(
                            taskId,
                            "NDVI",
                            parameters,
                            earthEngineService::computeNdvi
                    );

            CompletableFuture<Void> ndmiFuture =
                    computeAsync(
                            taskId,
                            "NDMI",
                            parameters,
                            earthEngineService::computeNdmi
                    );

            CompletableFuture<Void> priFuture =
                    computeAsync(
                            taskId,
                            "PRI",
                            parameters,
                            earthEngineService::computePri
                    );

            CompletableFuture<Void> ciRedEdgeFuture =
                    computeAsync(
                            taskId,
                            "CIrededge",
                            parameters,
                            earthEngineService::computeCiRedEdge
                    );

            CompletableFuture.allOf(
                    ndviFuture,
                    ndmiFuture,
                    priFuture,
                    ciRedEdgeFuture
            ).join();


            taskRepository.updateStatus(
                    taskId,
                    AnalysisStatus.COMPLETED,
                    null
            );

            System.out.println(
                    "Analysis task completed: " + taskId
            );

        } catch (Exception e) {
            handleFailure(taskId, unwrapException(e));
        }
    }

    private CompletableFuture<Void> computeAsync(
            UUID taskId,
            String indexName,
            AnalysisParameters parameters,
            IndexComputer computer
    ) {
        return CompletableFuture.runAsync(() -> {

            try {
                System.out.println(
                        "Starting " + indexName + " calculation: " + taskId
                );

                InputStream inputStream = computer.compute(parameters);

                computeAndSave(
                        taskId,
                        indexName,
                        inputStream
                );

            } catch (Exception e) {
                throw new CompletionException(e);
            }

        }, indexExecutor);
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

        String fileName = taskId + "_" + indexName + ".geotiff";

        resultRepository.save(
                taskId,
                indexName,
                fileName
        );

        System.out.println(
                "Saved analysis result: " + fileName
        );
    }

    private Exception unwrapException(Exception exception) {

        Throwable cause = exception;

        while (cause instanceof CompletionException
                && cause.getCause() != null) {
            cause = cause.getCause();
        }

        if (cause instanceof Exception e) {
            return e;
        }

        return new Exception(cause);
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

        taskExecutor.shutdown();

        try {
            while (!taskExecutor.awaitTermination(
                    1,
                    TimeUnit.MINUTES
            )) {
                System.out.println(
                        "Waiting for analysis tasks to finish..."
                );
            }

        } catch (InterruptedException e) {
            taskExecutor.shutdownNow();
            Thread.currentThread().interrupt();

        } finally {
            indexExecutor.shutdown();
        }
    }

    @FunctionalInterface
    private interface IndexComputer {
        InputStream compute(AnalysisParameters parameters)
                throws Exception;
    }
}
