
package services.analysis;

import configuration.Configurator;
import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.model.EarthEngineOperationStatus;
import dataaccess.repository.IAnalysisTaskRepository;
import dataaccess.repository.IAnalysisResultStorage;
import services.earthengine.IEarthEngineService;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AnalysisTaskScheduler implements IAnalysisTaskScheduler {

    private final IAnalysisTaskRepository repository;
    private final IEarthEngineService earthEngineService;
    private final IAnalysisResultStorage resultStorage;
    private final Configurator configurator;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public AnalysisTaskScheduler(
            IAnalysisTaskRepository repository,
            IEarthEngineService earthEngineService,
            IAnalysisResultStorage resultStorage,
            Configurator configurator
    ) {
        this.repository = repository;
        this.earthEngineService = earthEngineService;
        this.resultStorage = resultStorage;
        this.configurator = configurator;
    }

    public void start() {
        scheduler.scheduleWithFixedDelay(
                this::checkTasks,
                60,
                configurator.TASK_CHECK_DELAY,
                TimeUnit.SECONDS
        );

        System.out.println("AnalysisTaskScheduler started");
    }

    private void checkTasks() {

        for (AnalysisTask task : repository.findAll()) {

            if (task.getStatus() != AnalysisStatus.PROCESSING) {
                continue;
            }

            String operationName = task.getEarthEngineOperation();

            if (operationName == null || operationName.isBlank()) {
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
            String operationName
    ) throws Exception {

        EarthEngineOperationStatus operation =
                earthEngineService.getOperationStatus(operationName);

        if (!operation.isDone()) {
            return;
        }

        if (operation.hasError()) {

            task.setStatus(AnalysisStatus.FAILED);
            task.setErrorMessage(operation.getErrorMessage());

            repository.save(task);

            System.out.println(
                    "Analysis failed: " + task.getId()
            );

            return;
        }

        try (InputStream inputStream =
                     earthEngineService.downloadResult(operationName)) {

            Path resultPath = resultStorage.save(
                    task.getId(),
                    inputStream
            );

            task.setResultPath(resultPath.toString());
            task.setStatus(AnalysisStatus.COMPLETED);

            repository.save(task);

            System.out.println(
                    "Analysis completed and saved: " + task.getId()
            );
        }
    }

    @Override
    public void close() {
        scheduler.shutdown();
    }
}
