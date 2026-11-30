package dataaccess.connection;

import configuration.Configurator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresConnectionFactory
        implements IDbConnectionFactory {

    private final String url;
    private final String username;
    private final String password;

    public PostgresConnectionFactory(Configurator configurator) {
        this.url = configurator.DB_URL;
        this.username = configurator.DB_USERNAME;
        this.password = configurator.DB_PASSWORD;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                url,
                username,
                password
        );
    }
}