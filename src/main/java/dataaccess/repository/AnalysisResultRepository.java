package dataaccess.repository;

import dataaccess.connection.IDbConnectionFactory;
import dataaccess.model.AnalysisResult;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AnalysisResultRepository
        implements IAnalysisResultRepository {

    private final IDbConnectionFactory connectionFactory;

    public AnalysisResultRepository(
            IDbConnectionFactory connectionFactory
    ) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public void save(
            UUID taskId,
            String indexName,
            String fileName
    ) throws SQLException {

        String sql = """
                INSERT INTO analysis_results (
                    task_id,
                    index_name,
                    file_name
                )
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, taskId);
            statement.setString(2, indexName);
            statement.setString(3, fileName);

            statement.executeUpdate();
        }
    }

    @Override
    public List<AnalysisResult> findByTaskId(UUID taskId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM analysis_results
                WHERE task_id = ?
                ORDER BY index_name
                """;

        List<AnalysisResult> results = new ArrayList<>();

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(mapResult(resultSet));
                }
            }
        }

        return results;
    }

    @Override
    public Optional<AnalysisResult> findByTaskIdAndIndex(
            UUID taskId,
            String indexName
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM analysis_results
                WHERE task_id = ?
                  AND index_name = ?
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, taskId);
            statement.setString(2, indexName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapResult(resultSet));
            }
        }
    }

    @Override
    public void deleteByTaskId(UUID taskId) throws SQLException {
        String sql = """
                DELETE FROM analysis_results
                WHERE task_id = ?
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, taskId);
            statement.executeUpdate();
        }
    }

    private AnalysisResult mapResult(ResultSet resultSet)
            throws SQLException {

        return new AnalysisResult(
                resultSet.getLong("id"),
                resultSet.getString("index_name"),
                resultSet.getString("file_name"),
                resultSet.getObject(
                        "created_at",
                        java.time.OffsetDateTime.class
                )
        );
    }
}