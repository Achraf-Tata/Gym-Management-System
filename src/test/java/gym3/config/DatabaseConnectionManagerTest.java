package gym3.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class DatabaseConnectionManagerTest {

    private DatabaseConnectionManager connectionManager;

    @BeforeEach
    void setUp() {
        DatabaseConnectionManager.resetInstance();
        connectionManager = DatabaseConnectionManager.getInstance("application-test.properties");
    }

    @AfterEach
    void tearDown() {
        DatabaseConnectionManager.resetInstance();
    }

    @Test
    @DisplayName("Should return valid database connection using DriverManager")
    void shouldReturnValidConnection() throws SQLException {
        Connection connection = connectionManager.getConnection();
        assertThat(connection).isNotNull();
        assertThat(connection.isValid(2)).isTrue();
    }

    @Test
    @DisplayName("Should maintain singleton instance")
    void shouldMaintainSingletonInstance() {
        DatabaseConnectionManager secondInstance = DatabaseConnectionManager.getInstance("application-test.properties");
        assertThat(connectionManager).isSameAs(secondInstance);
    }

    @Test
    @DisplayName("Should execute schema creation and query tables in memory database")
    void shouldExecuteSchemaAndQuery() throws SQLException {
        InputStream schemaStream = getClass().getClassLoader().getResourceAsStream("db/schema.sql");
        assertThat(schemaStream).isNotNull();

        String schemaSql = new BufferedReader(new InputStreamReader(schemaStream))
                .lines()
                .collect(Collectors.joining("\n"));

        Connection connection = connectionManager.getConnection();
        try (Statement statement = connection.createStatement()) {
            for (String sqlStatement : schemaSql.split(";")) {
                if (!sqlStatement.trim().isEmpty()) {
                    statement.execute(sqlStatement.trim());
                }
            }

            try (ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM `user`")) {
                assertThat(resultSet.next()).isTrue();
                assertThat(resultSet.getInt(1)).isEqualTo(0);
            }
        }
    }
}
