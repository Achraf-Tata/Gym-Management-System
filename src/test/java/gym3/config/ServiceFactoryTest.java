package gym3.config;

import gym3.model.User;
import gym3.model.domain.Coach;
import gym3.model.domain.Member;
import gym3.repository.DAOFactory;
import gym3.repository.H2DAOFactory;
import gym3.repository.MySQLDAOFactory;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceFactoryTest {
    @BeforeEach
    @AfterEach
    void resetDatabase() {
        DatabaseConnectionManager.resetInstance();
    }

    @Test
    void selectsMySqlFromTheApplicationConfiguration() {
        DAOFactory factory = ServiceFactory.repositories();

        assertThat(factory).isInstanceOf(MySQLDAOFactory.class);
        assertThat(factory.userRepository()).isNotNull();
        assertThat(factory.memberRepository()).isNotNull();
        assertThat(factory.coachRepository()).isNotNull();
    }

    @Test
    void createsAllThreeRepositoriesForTheConfiguredH2Database() throws Exception {
        var database = DatabaseConnectionManager.getInstance("application-account-test.properties");
        try (var connection = database.getConnection();
             var schema = new InputStreamReader(
                     Objects.requireNonNull(getClass().getResourceAsStream("/db/schema.sql")),
                     StandardCharsets.UTF_8)) {
            RunScript.execute(connection, schema);
            DAOFactory factory = ServiceFactory.repositories();
            assertThat(factory).isInstanceOf(H2DAOFactory.class);

            assertThat(factory.userRepository().save(new User("Taylor", "test@example.com", "stored"))).isTrue();
            assertThat(factory.memberRepository().save(new Member(null, null, "M-1", "Jordan",
                    null, null, null, null, null, null, null, null, null))).isTrue();
            assertThat(factory.coachRepository().save(new Coach("C-1", "Morgan",
                    null, null, null, null, null))).isTrue();

            assertThat(factory.userRepository().findUsernameByEmail("test@example.com")).isEqualTo("Taylor");
            assertThat(factory.memberRepository().findNameByMemberId("M-1")).isEqualTo("Jordan");
            assertThat(factory.coachRepository().findById("C-1").map(Coach::name)).contains("Morgan");
        }
    }
}
