package gym3.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;

import java.sql.SQLException;

class MemberRepositoryTest {
    @Nested
    class H2 extends MemberRepositoryContractTest {
        private RepositoryTestDatabase database;

        @Override
        protected MemberRepository createRepository() throws Exception {
            database = new RepositoryTestDatabase();
            return new JdbcMemberRepository(database.jdbcHelper());
        }

        @AfterEach
        void closeDatabase() throws SQLException {
            if (database != null) {
                database.close();
            }
        }
    }

    @Nested
    class InMemory extends MemberRepositoryContractTest {
        @Override
        protected MemberRepository createRepository() {
            return new InMemoryMemberRepository();
        }
    }
}
