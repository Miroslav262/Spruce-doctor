package dataaccess.repository;

import dataaccess.connection.IDbConnectionFactory;
import dataaccess.model.AnalysisStatus;
import dataaccess.model.AnalysisTask;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AnalysisTaskRepository
        implements IAnalysisTaskRepository {

    private final IDbConnectionFactory connectionFactory;

    public AnalysisTaskRepository(
            IDbConnectionFactory connectionFactory
    ) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public void save(AnalysisTask task) throws SQLException {
        String sql = """
                INSERT INTO analysis_tasks (
                    id,
                    status,
                    geo_json,
                    date_start,
                    date_end,
                    cloud_max,
                    error_message,
                    created_at,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, task.getId());
            statement.setString(2, task.getStatus().name());
            statement.setString(3, task.getGeoJson());
            statement.setObject(4, task.getDateStart());
            statement.setObject(5, task.getDateEnd());
            statement.setDouble(6, task.getCloudMax());
            statement.setString(7, task.getErrorMessage());
            statement.setObject(8, task.getCreatedAt());
            statement.setObject(9, task.getUpdatedAt());

            statement.executeUpdate();
        }
    }

    @Override
    public Optional<AnalysisTask> findById(UUID id)
            throws SQLException {

        String sql = """
                SELECT *
                FROM analysis_tasks
                WHERE id = ?
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapTask(resultSet));
            }
        }
    }

    @Override
    public List<AnalysisTask> findAll() throws SQLException {
        String sql = """
                SELECT *
                FROM analysis_tasks
                ORDER BY created_at DESC
                """;

        List<AnalysisTask> tasks = new ArrayList<>();

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                tasks.add(mapTask(resultSet));
            }
        }

        return tasks;
    }

    @Override
    public void updateStatus(
            UUID id,
            AnalysisStatus status,
            String errorMessage
    ) throws SQLException {

        String sql = """
                UPDATE analysis_tasks
                SET status = ?,
                    error_message = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setString(1, status.name());
            statement.setString(2, errorMessage);
            statement.setObject(3, id);

            statement.executeUpdate();
        }
    }

    @Override
    public void delete(UUID id) throws SQLException {
        String sql = """
                DELETE FROM analysis_tasks
                WHERE id = ?
                """;

        try (
                Connection connection = connectionFactory.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, id);
            statement.executeUpdate();
        }
    }

    private AnalysisTask mapTask(ResultSet resultSet)
            throws SQLException {

        return new AnalysisTask(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("geo_json"),
                resultSet.getObject("date_start", java.time.LocalDate.class),
                resultSet.getObject("date_end", java.time.LocalDate.class),
                resultSet.getDouble("cloud_max"),
                AnalysisStatus.valueOf(
                        resultSet.getString("status")
                ),
                resultSet.getString("error_message"),
                resultSet.getObject(
                        "created_at",
                        java.time.OffsetDateTime.class
                ),
                resultSet.getObject(
                        "updated_at",
                        java.time.OffsetDateTime.class
                )
        );
    }
}