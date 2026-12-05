package gym3.config;

import gym3.controller.AfterLoginController;
import gym3.controller.ChangePasswordController;
import gym3.controller.DeleteAccountController;
import gym3.controller.ForgetPasswordController;
import gym3.controller.LoginController;
import gym3.controller.MyProfController;
import gym3.controller.RecoveryAccountController;
import gym3.controller.SignupController;
import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.domain.Coach;
import gym3.model.domain.Member;
import gym3.repository.DAOFactory;
import gym3.repository.H2DAOFactory;
import gym3.repository.MySQLDAOFactory;
import gym3.service.notification.ConsoleNotificationSender;
import gym3.service.security.BCryptPasswordEncoder;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
            assertThat(factory.memberRepository().save(Member.builder().memberId("M-1").name("Jordan").build()))
                    .isTrue();
            assertThat(factory.coachRepository().save(Coach.builder().coachId("C-1").name("Morgan").build()))
                    .isTrue();

            assertThat(factory.userRepository().findUsernameByEmail("test@example.com")).isEqualTo("Taylor");
            assertThat(factory.memberRepository().findNameByMemberId("M-1")).isEqualTo("Jordan");
            assertThat(factory.coachRepository().findById("C-1").map(Coach::name)).contains("Morgan");
        }
    }

    @Test
    void wiresServicesAndInstantiatesAllControllers() {
        DatabaseConnectionManager.getInstance("application-account-test.properties");
        ServiceFactory container = new ServiceFactory(
                ServiceFactory.repositories(),
                new ConsoleNotificationSender(),
                new BCryptPasswordEncoder()
        );

        assertThat(container.authService()).isNotNull();
        assertThat(container.passwordResetService()).isNotNull();
        assertThat(container.userProfileService()).isNotNull();
        assertThat(container.coachService()).isNotNull();
        assertThat(container.memberService()).isNotNull();
        assertThat(container.billingService()).isNotNull();
        assertThat(container.reportService()).isNotNull();
        assertThat(container.sceneNavigator()).isNotNull();

        assertThat(container.createController(LoginController.class)).isInstanceOf(LoginController.class);
        assertThat(container.createController(SignupController.class)).isInstanceOf(SignupController.class);
        assertThat(container.createController(ForgetPasswordController.class)).isInstanceOf(ForgetPasswordController.class);
        assertThat(container.createController(ChangePasswordController.class)).isInstanceOf(ChangePasswordController.class);
        assertThat(container.createController(DeleteAccountController.class)).isInstanceOf(DeleteAccountController.class);
        assertThat(container.createController(MyProfController.class)).isInstanceOf(MyProfController.class);
        assertThat(container.createController(RecoveryAccountController.class)).isInstanceOf(RecoveryAccountController.class);
        assertThat(container.createController(AfterLoginController.class)).isInstanceOf(AfterLoginController.class);

        assertThatThrownBy(() -> container.createController(null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> container.createController(String.class)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new ServiceFactory(null, new ConsoleNotificationSender(), new BCryptPasswordEncoder()))
                .isInstanceOf(ValidationException.class);
    }
}
