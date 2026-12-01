package dataaccess.repository;

import dataaccess.model.AnalysisTask;
import dataaccess.model.AnalysisStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IAnalysisTaskRepository {

    void save(AnalysisTask task) throws SQLException;

    Optional<AnalysisTask> findById(UUID id) throws SQLException;

    List<AnalysisTask> findAll() throws SQLException;

    void updateStatus(
            UUID id,
            AnalysisStatus status,
            String errorMessage
    ) throws SQLException;

    void delete(UUID id) throws SQLException;

    List<AnalysisTask> findPage(
            int page,
            int pageSize
    ) throws SQLException;

    long count() throws SQLException;
}