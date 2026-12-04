package gym3.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;

import java.sql.SQLException;

class UserRepositoryTest {
    @Nested
    class H2 extends UserRepositoryContractTest {
        private RepositoryTestDatabase database;

        @Override
        protected UserRepository createRepository() throws Exception {
            database = new RepositoryTestDatabase();
            return new JdbcUserRepository(database.jdbcHelper());
        }

        @AfterEach
        void closeDatabase() throws SQLException {
            if (database != null) {
                database.close();
            }
        }
    }

    @Nested
    class InMemory extends UserRepositoryContractTest {
        @Override
        protected UserRepository createRepository() {
            return new InMemoryUserRepository();
        }
    }
}
