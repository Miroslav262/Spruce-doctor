package dataaccess.repository;

import com.google.common.base.Optional;
import dataaccess.model.Analysis;
import dataaccess.model.AnalysisStatus;

import java.util.List;
import java.util.UUID;

public interface AnalysisRepository {

    void save(Analysis analysis);

    Optional<Analysis> findById(UUID id);

    List<Analysis> findByStatus(AnalysisStatus status);

    void update(Analysis analysis);
}