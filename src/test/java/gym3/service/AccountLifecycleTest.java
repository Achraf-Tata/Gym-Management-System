package gym3.service;

import gym3.config.DatabaseConnectionManager;
import gym3.config.ServiceFactory;
import gym3.model.SignupDTO;
import gym3.model.User;
import gym3.model.data;
import gym3.model.domain.Admin;
import gym3.repository.UserRepository;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class AccountLifecycleTest {
    private static final String EMAIL = "demo@example.com";
    private static final String PASSWORD = "Demo'Password";
    private final RecordingEmail mail = new RecordingEmail();
    private final MutableClock clock = new MutableClock();
    private UserRepository users;
    private AuthService auth;
    private UserProfileService profiles;
    private PasswordResetService reset;

    @BeforeEach
    void setUp() throws Exception {
        DatabaseConnectionManager.resetInstance();
        var manager = DatabaseConnectionManager.getInstance("application-account-test.properties");
        try (var schema = new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/db/schema.sql")), StandardCharsets.UTF_8)) {
            RunScript.execute(manager.getConnection(), schema);
        }
        users = ServiceFactory.repositories().userRepository();
        auth = new AuthService(users, mail);
        profiles = new UserProfileService();
        reset = new PasswordResetService(users, mail, clock);
    }

    @AfterEach
    void tearDown() {
        data.useremail = null;
        DatabaseConnectionManager.resetInstance();
    }

    @Test
    void signupHashesThePasswordAndRejectsDuplicateEmail() throws Exception {
        createAccount();
        assertThat(users.findByEmail(EMAIL).orElseThrow().getPassword()).startsWith("$2a$").isNotEqualTo(PASSWORD);
        assertThat(auth.register(new SignupDTO("Someone Else", EMAIL, "Another password"))).isFalse();
        assertThat(mail.welcomeMessages).isEqualTo(1);
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isTrue();
        assertThat(auth.authenticate(EMAIL, "demo'password")).isFalse();
    }

    @Test
    void legacyAccountCanSignInAndChangeToAHashedPassword() throws Exception {
        assertThat(users.save(new User("Demo", EMAIL, PASSWORD))).isTrue();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isTrue();
        assertThat(auth.changePassword(EMAIL, "demo'password", "New password")).isFalse();
        assertThat(auth.changePassword(EMAIL, PASSWORD, "New password")).isTrue();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isFalse();
        assertThat(auth.authenticate(EMAIL, "New password")).isTrue();
        assertThat(users.findByEmail(EMAIL).orElseThrow().getPassword()).startsWith("$2a$");
    }

    @Test
    void profileOnlyReturnsPublicFieldsAndDeletionRemovesTheAccount() throws Exception {
        createAccount();
        assertThat(profiles.findProfile(EMAIL)).contains(new Admin("O'Connor", EMAIL));
        assertThat(profiles.deleteAccount(EMAIL)).isTrue();
        assertThat(profiles.findProfile(EMAIL)).isEmpty();
        assertThat(profiles.deleteAccount(EMAIL)).isFalse();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isFalse();
    }

    @Test
    void resetRequiresVerificationAndCanOnlyBeUsedOnce() throws Exception {
        createAccount();
        assertThat(reset.sendCode(EMAIL)).isEqualTo(PasswordResetService.DeliveryResult.SENT);
        assertThat(mail.code).matches("[0-9]{6}");
        assertThat(reset.resetPassword("Unverified")).isFalse();
        assertThat(reset.verifyCode("wrong")).isFalse();
        assertThat(reset.verifyCode(mail.code)).isTrue();
        assertThat(reset.verifyCode(mail.code)).isFalse();
        assertThat(reset.resetPassword("New password")).isTrue();
        assertThat(reset.resetPassword("Repeated")).isFalse();
        assertThat(auth.authenticate(EMAIL, "New password")).isTrue();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isFalse();
    }

    @Test
    void resetExpiresEvenAfterVerification() throws Exception {
        createAccount();
        assertThat(reset.sendCode(EMAIL)).isEqualTo(PasswordResetService.DeliveryResult.SENT);
        assertThat(reset.verifyCode(mail.code)).isTrue();
        clock.now = clock.now.plus(Duration.ofMinutes(10));
        assertThat(reset.resetPassword("Expired attempt")).isFalse();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isTrue();
    }

    @Test
    void fiveIncorrectAttemptsInvalidateTheCode() throws Exception {
        createAccount();
        assertThat(reset.sendCode(EMAIL)).isEqualTo(PasswordResetService.DeliveryResult.SENT);
        for (int attempt = 0; attempt < 5; attempt++) {
            assertThat(reset.verifyCode("wrong")).isFalse();
        }
        assertThat(reset.verifyCode(mail.code)).isFalse();
    }

    @Test
    void failedDeliveryDoesNotUndoSignupAndDoesNotEnableReset() throws Exception {
        mail.available = false;
        createAccount();
        assertThat(auth.authenticate(EMAIL, PASSWORD)).isTrue();
        assertThat(reset.sendCode(EMAIL)).isEqualTo(PasswordResetService.DeliveryResult.EMAIL_UNAVAILABLE);
        assertThat(reset.verifyCode(mail.code)).isFalse();
        assertThat(reset.resetPassword("Invalid reset")).isFalse();
    }

    @Test
    void unknownAccountDoesNotReceiveAMessage() throws Exception {
        assertThat(reset.sendCode("unknown@example.com"))
                .isEqualTo(PasswordResetService.DeliveryResult.ACCOUNT_NOT_FOUND);
        assertThat(mail.code).isNull();
    }

    private void createAccount() throws Exception {
        assertThat(auth.register(new SignupDTO("O'Connor", EMAIL, PASSWORD))).isTrue();
    }

    private static final class RecordingEmail extends EmailNotificationService {
        private boolean available = true;
        private int welcomeMessages;
        private String code;

        RecordingEmail() {
            super("test@example.com", "", "localhost", "587");
        }

        @Override
        public boolean sendWelcome(String recipient, String username) {
            welcomeMessages++;
            return available;
        }

        @Override
        public boolean sendOtp(String recipient, String otp) {
            code = otp;
            return available;
        }

        @Override
        public boolean sendPasswordUpdated(String recipient, String username) {
            return available;
        }
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(now, zone);
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
