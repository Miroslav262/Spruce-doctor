package services.analysis;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.model.EarthEngineOperationStatus;
import dataaccess.repository.IAnalysisTaskRepository;
import services.earthengine.EarthEngineService;
import services.earthengine.IEarthEngineService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AnalysisTaskScheduler implements AutoCloseable {

    private final IAnalysisTaskRepository repository;
    private final IEarthEngineService earthEngineService;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public AnalysisTaskScheduler(
            IAnalysisTaskRepository repository,
            IEarthEngineService earthEngineService) {

        this.repository = repository;
        this.earthEngineService = earthEngineService;
    }

    public void start() {

        scheduler.scheduleWithFixedDelay(
                this::checkTasks,
                60,
                60,
                TimeUnit.SECONDS
        );

        System.out.println(
                "AnalysisTaskScheduler started"
        );
    }

    private void checkTasks() {

        for (AnalysisTask task : repository.findAll()) {

            if (task.getStatus() != AnalysisStatus.PROCESSING) {
                continue;
            }

            String operationName =
                    task.getEarthEngineOperation();

            if (operationName == null
                    || operationName.isBlank()) {
                continue;
            }

            try {
                checkTask(task, operationName);

            } catch (Exception e) {

                System.err.println(
                        "Failed to check task: " + task.getId()
                );

                e.printStackTrace();
            }
        }
    }

    private void checkTask(
            AnalysisTask task,
            String operationName) throws Exception {

        EarthEngineOperationStatus operation =
                earthEngineService.getOperationStatus(
                        operationName
                );

        if (!operation.isDone()) {
            return;
        }

        if (operation.hasError()) {

            task.setStatus(AnalysisStatus.FAILED);
            task.setErrorMessage(
                    operation.getErrorMessage()
            );

            System.out.println(
                    "Analysis failed: " + task.getId()
            );

        } else {

            task.setStatus(AnalysisStatus.COMPLETED);

            System.out.println(
                    "Analysis completed: " + task.getId()
            );
        }

        repository.save(task);
    }

    @Override
    public void close() {
        scheduler.shutdown();
    }
}