package services.analysis;

import dataaccess.model.AnalysisTask;

import java.util.Optional;
import java.util.UUID;

public interface IAnalysisService {
    public UUID createAnalysis(String geoJson) throws Exception;

    public Optional<AnalysisTask> getAnalysis(UUID id);

    public void deleteAnalysis(UUID id);
}
