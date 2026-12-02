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
    public interface StatementConfigurer {
        void configure(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    public interface RowMapper<T> {
        T mapRow(ResultSet resultSet) throws SQLException;
    }

    @FunctionalInterface
    private interface ResultSetHandler<R> {
        R handle(ResultSet resultSet) throws SQLException;
    }

    public <T> List<T> queryForList(String sql, StatementConfigurer configurer, RowMapper<T> mapper) {
        validateMapper(mapper);
        return executeQuery(sql, configurer, resultSet -> {
            List<T> results = new ArrayList<>();
            while (resultSet.next()) {
                results.add(mapper.mapRow(resultSet));
            }
            return results;
        });
    }

    public <T> Optional<T> queryForObject(String sql, StatementConfigurer configurer, RowMapper<T> mapper) {
        validateMapper(mapper);
        return executeQuery(sql, configurer, resultSet -> {
            if (resultSet.next()) {
                return Optional.ofNullable(mapper.mapRow(resultSet));
            }
            return Optional.empty();
        });
    }

    public int executeUpdate(String sql, StatementConfigurer configurer) {
        validateSql(sql);

        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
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

    private <R> R executeQuery(String sql, StatementConfigurer configurer, ResultSetHandler<R> handler) {
        validateSql(sql);

        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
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
