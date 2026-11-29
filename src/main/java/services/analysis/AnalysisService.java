package services.analysis;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.repository.IAnalysisResultStorage;
import dataaccess.repository.IAnalysisTaskRepository;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public class AnalysisService implements IAnalysisService{

    private final IAnalysisTaskRepository repository;
    private final IGeoJsonValidationService validationService;
    private final IAnalysisTaskProcessor processor;
    private final IAnalysisResultStorage resultStorage;

    public AnalysisService(
            IAnalysisTaskRepository repository,
            IGeoJsonValidationService validationService,
            IAnalysisTaskProcessor processor,
            IAnalysisResultStorage resultStorage
    ) {
        this.repository = repository;
        this.validationService = validationService;
        this.processor = processor;
        this.resultStorage = resultStorage;
    }

    public UUID createAnalysis(String geoJson) throws Exception {

        validationService.validate(geoJson);

        AnalysisTask task = new AnalysisTask(geoJson);

        repository.save(task);

        try {
            processor.submit(task.getId());
        } catch (Exception e) {
            task.setStatus(AnalysisStatus.FAILED);
            task.setErrorMessage(
                    "Failed to submit analysis: " + e.getMessage()
            );
            repository.save(task);

            throw e;
        }

        return task.getId();
    }

    public Optional<AnalysisTask> getAnalysis(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void deleteAnalysis(UUID id) throws IOException {

        Optional<AnalysisTask> optionalTask = repository.findById(id);

        if (optionalTask.isEmpty()) {
            return;
        }

        AnalysisTask task = optionalTask.get();

        if (task.getStatus() == AnalysisStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Cannot delete an analysis while it is processing"
            );
        }

        resultStorage.delete(id);

        repository.delete(id);
    }
}