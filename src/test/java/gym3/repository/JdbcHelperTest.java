package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcHelperTest {

    @Test
    void executesUpdatesAndQueriesAndClosesResourcesDeterministically() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            JdbcHelper jdbc = database.jdbcHelper();

            int inserted = jdbc.executeUpdate(
                    "INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    "C-10", "Alex", "Downtown", "Male", "0612345678", "Active", ""
            );
            assertThat(inserted).isEqualTo(1);

            Optional<String> foundName = jdbc.queryForObject(
                    "SELECT name FROM coach WHERE coachid = ?",
                    rs -> rs.getString("name"),
                    "C-10"
            );
            assertThat(foundName).contains("Alex");

            assertThat(jdbc.queryForObject("SELECT name FROM coach WHERE coachid = ?", rs -> rs.getString("name"), "MISSING"))
                    .isEmpty();

            List<String> allNames = jdbc.queryForList("SELECT name FROM coach ORDER BY coachid", rs -> rs.getString("name"));
            assertThat(allNames).containsExactly("Alex");
            assertThatThrownBy(() -> allNames.add("Other")).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Test
    void distinguishesDuplicateKeyErrorsFromOtherSqlFailures() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            JdbcHelper jdbc = database.jdbcHelper();
            String sql = "INSERT INTO `user` (username, email, password) VALUES (?, ?, ?)";
            jdbc.executeUpdate(sql, "admin", "admin@gym.com", "secret");

            assertThatThrownBy(() -> jdbc.executeUpdate(sql, "admin2", "admin@gym.com", "secret2"))
                    .isInstanceOf(DatabaseException.class)
                    .satisfies(ex -> assertThat(JdbcHelper.isDuplicateKey((DatabaseException) ex)).isTrue());

            assertThatThrownBy(() -> jdbc.queryForList("SELECT * FROM missing_table", rs -> rs.getString(1)))
                    .isInstanceOf(DatabaseException.class)
                    .satisfies(ex -> assertThat(JdbcHelper.isDuplicateKey((DatabaseException) ex)).isFalse());

            assertThat(JdbcHelper.isDuplicateKey(new DatabaseException("wrapped", new SQLException("other", "23505"))))
                    .isTrue();
            assertThat(JdbcHelper.isDuplicateKey(new DatabaseException("no cause"))).isFalse();
        }
    }

    @Test
    void rejectsBlankSqlAndNullMapper() throws Exception {
        try (var database = new RepositoryTestDatabase()) {
            JdbcHelper jdbc = database.jdbcHelper();

            assertThatThrownBy(() -> jdbc.queryForList("  ", rs -> rs.getString(1)))
                    .isInstanceOf(ValidationException.class);
            assertThatThrownBy(() -> jdbc.executeUpdate(null))
                    .isInstanceOf(ValidationException.class);
            assertThatThrownBy(() -> jdbc.queryForObject("SELECT 1", null))
                    .isInstanceOf(ValidationException.class);
        }
    }
}
