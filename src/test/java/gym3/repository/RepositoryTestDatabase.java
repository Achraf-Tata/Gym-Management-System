package gym3.repository;

import org.h2.tools.RunScript;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;

final class RepositoryTestDatabase implements AutoCloseable {
    private final String url = "jdbc:h2:mem:repository_" + UUID.randomUUID()
            + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE";
    private final Connection keeper;

    RepositoryTestDatabase() throws Exception {
        keeper = DriverManager.getConnection(url, "sa", "");
        try (var script = new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/db/schema.sql")),
                StandardCharsets.UTF_8)) {
            RunScript.execute(keeper, script);
        } catch (Exception e) {
            close();
            throw e;
        }
    }

    JdbcHelper jdbcHelper() {
        return new JdbcHelper(() -> DriverManager.getConnection(url, "sa", ""));
    }

    @Override
    public void close() throws SQLException {
        keeper.close();
    }
}
