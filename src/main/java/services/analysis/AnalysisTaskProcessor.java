package services.analysis;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.repository.IAnalysisTaskRepository;
import services.earthengine.IEarthEngineService;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AnalysisTaskProcessor implements IAnalysisTaskProcessor {

    private final IAnalysisTaskRepository repository;
    private final IEarthEngineService earthEngineService;

    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    public AnalysisTaskProcessor(
            IAnalysisTaskRepository repository,
            IEarthEngineService earthEngineService) {

        this.repository = repository;
        this.earthEngineService = earthEngineService;
    }

    public void submit(UUID taskId) {
        executor.submit(() -> process(taskId));
    }

    private void process(UUID taskId) {

        AnalysisTask task = repository.findById(taskId)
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

        try {
            task.setStatus(AnalysisStatus.PROCESSING);
            repository.save(task);

            System.out.println(
                    "Starting analysis task: " + taskId
            );

            String operationName =
                    earthEngineService.startAnalysis(
                            task.getGeoJson()
                    );

            task.setEarthEngineOperation(operationName);
            repository.save(task);

            System.out.println(
                    "Earth Engine operation started: "
                            + operationName
            );

        } catch (Exception e) {

            task.setStatus(AnalysisStatus.FAILED);
            task.setErrorMessage(e.getMessage());

            repository.save(task);

            System.err.println(
                    "Analysis task failed: " + taskId
            );

            e.printStackTrace();
        }
    }

    @Override
    public void close() {
        executor.shutdown();
    }
}