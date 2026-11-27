package classes;

import java.sql.SQLException;

public interface IApplicationFactory extends AutoCloseable{
    public <T> void addSingleton(Class<T> type, T instance);

    public <T> T get(Class<T> type);

    @Override
    public void close() throws SQLException;
}
