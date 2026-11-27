package services.analysis;

import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;
import dataaccess.repository.IAnalysisTaskRepository;

import java.util.Optional;
import java.util.UUID;

public class AnalysisService implements IAnalysisService{

    private final IAnalysisTaskRepository repository;
    private final GeoJsonValidationService validationService;
    private final AnalysisTaskProcessor processor;

    public AnalysisService(
            IAnalysisTaskRepository repository,
            GeoJsonValidationService validationService,
            AnalysisTaskProcessor processor) {

        this.repository = repository;
        this.validationService = validationService;
        this.processor = processor;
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

    public void deleteAnalysis(UUID id) {
        repository.delete(id);
    }
}