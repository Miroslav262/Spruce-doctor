package dataaccess.repository;

import dataaccess.model.AnalysisTask;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IAnalysisTaskRepository {

    void save(AnalysisTask task);

    Optional<AnalysisTask> findById(UUID id);

    List<AnalysisTask> findAll();

    void delete(UUID id);
}