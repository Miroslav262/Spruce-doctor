package dataaccess.repository;

import dataaccess.model.AnalysisResult;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IAnalysisResultRepository {

    void save(
            UUID taskId,
            String indexName,
            String fileName
    ) throws SQLException;

    List<AnalysisResult> findByTaskId(
            UUID taskId
    ) throws SQLException;

    Optional<AnalysisResult> findByTaskIdAndIndex(
            UUID taskId,
            String indexName
    ) throws SQLException;

    void deleteByTaskId(UUID taskId) throws SQLException;
}