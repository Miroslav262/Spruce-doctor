/*
package services;

import com.google.common.base.Optional;
import dataaccess.model.Analysis;
import dataaccess.model.AnalysisStatus;
import dataaccess.repository.AnalysisRepository;
import dataaccess.repository.FileRepository;
import services.earthengine.EarthEngineService;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

public class AnalysisService {

    private final AnalysisRepository repository;
    private final FileRepository fileRepository;
    private final GeoJsonService geoJsonService;
    private final EarthEngineService earthEngineService;

    public AnalysisService(
            AnalysisRepository repository,
            FileRepository fileRepository,
            GeoJsonService geoJsonService,
            EarthEngineService earthEngineService
    ) {
        this.repository = repository;
        this.fileRepository = fileRepository;
        this.geoJsonService = geoJsonService;
        this.earthEngineService = earthEngineService;
    }

    public Analysis createAnalysis(
            InputStream input
    ) throws Exception {

        UUID id = UUID.randomUUID();

        Path inputPath =
                fileRepository.saveInput(id, input);

        geoJsonService.validate(inputPath);

        Analysis analysis = new Analysis();
        analysis.setId(id);
        analysis.setInputFilePath(inputPath.toString());
        analysis.setStatus(AnalysisStatus.PENDING);
        analysis.setCreatedAt(LocalDateTime.now());

        repository.save(analysis);

        try {

            String operation =
                    earthEngineService.startAnalysis(inputPath);

            analysis.setEarthEngineOperation(operation);
            analysis.setStatus(AnalysisStatus.PROCESSING);
            analysis.setUpdatedAt(LocalDateTime.now());

            repository.update(analysis);

        } catch (Exception e) {
            analysis.setStatus(AnalysisStatus.FAILED);
            analysis.setErrorMessage(e.getMessage());

            repository.update(analysis);
            throw e;
        }

        return analysis;
    }

    public Optional<Analysis> getAnalysis(UUID id) {
        return repository.findById(id);
    }
}
*/
