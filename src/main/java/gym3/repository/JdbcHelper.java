package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcHelper.class);

    @FunctionalInterface
    interface ConnectionProvider {
        Connection getConnection() throws SQLException;
    }

    @FunctionalInterface
    public interface StatementConfigurer {
        void configure(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    private interface ResultSetHandler<R> {
        R handle(ResultSet resultSet) throws SQLException;
    }

    private final ConnectionProvider connections;

    public JdbcHelper() {
        this(() -> DatabaseConnectionManager.getInstance().getConnection());
    }

    JdbcHelper(ConnectionProvider connections) {
        this.connections = connections;
    }

    public <T> List<T> queryForList(String sql, RowMapper<T> mapper, Object... params) {
        return queryForList(sql, bindParams(params), mapper);
    }

    public <T> List<T> queryForList(String sql, StatementConfigurer configurer, RowMapper<T> mapper) {
        validateMapper(mapper);
        return executeQuery(sql, configurer, resultSet -> {
            List<T> results = new ArrayList<>();
            while (resultSet.next()) {
                results.add(mapper.map(resultSet));
            }
            return List.copyOf(results);
        });
    }

    public <T> Optional<T> queryForObject(String sql, RowMapper<T> mapper, Object... params) {
        return queryForObject(sql, bindParams(params), mapper);
    }

    public <T> Optional<T> queryForObject(String sql, StatementConfigurer configurer, RowMapper<T> mapper) {
        validateMapper(mapper);
        return executeQuery(sql, configurer, resultSet -> {
            if (resultSet.next()) {
                return Optional.ofNullable(mapper.map(resultSet));
            }
            return Optional.empty();
        });
    }

    public int executeUpdate(String sql, Object... params) {
        return executeUpdate(sql, bindParams(params));
    }

    public int executeUpdate(String sql, StatementConfigurer configurer) {
        validateSql(sql);

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (configurer != null) {
                configurer.configure(statement);
            }
            return statement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            LOGGER.warn("Database integrity constraint violated for SQL: {}", sql);
            throw new DatabaseException("Database constraint violation", e);
        } catch (SQLException e) {
            LOGGER.error("Failed to execute database update: {}", sql, e);
            throw new DatabaseException("Failed to execute database update", e);
        }
    }

    static boolean isDuplicateKey(DatabaseException failure) {
        if (!(failure.getCause() instanceof SQLException cause)) {
            return false;
        }
        // H2 reports a dedicated SQL state. MySQL uses the integrity state with error 1062.
        return "23505".equals(cause.getSQLState())
                || ("23000".equals(cause.getSQLState()) && cause.getErrorCode() == 1062);
    }

    private <R> R executeQuery(String sql, StatementConfigurer configurer, ResultSetHandler<R> handler) {
        validateSql(sql);

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (configurer != null) {
                configurer.configure(statement);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                return handler.handle(resultSet);
            }
        } catch (SQLException e) {
            LOGGER.error("Failed to execute database query: {}", sql, e);
            throw new DatabaseException("Failed to execute database query", e);
        }
    }

    private StatementConfigurer bindParams(Object... params) {
        if (params == null || params.length == 0) {
            return null;
        }
        return statement -> {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
        };
    }

    private void validateSql(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new ValidationException("SQL statement cannot be null or blank");
        }
    }

    private <T> void validateMapper(RowMapper<T> mapper) {
        if (mapper == null) {
            throw new ValidationException("Row mapper cannot be null");
        }
    }
}
