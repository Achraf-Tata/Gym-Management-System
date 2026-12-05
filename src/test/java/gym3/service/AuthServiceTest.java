package gym3.service;

import gym3.exception.ValidationException;
import gym3.model.SignupDTO;
import gym3.model.User;
import gym3.model.data;
import gym3.repository.UserRepository;
import gym3.service.notification.NotificationSender;
import gym3.service.security.PasswordEncoder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailNotificationService emailNotifications;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        data.useremail = null;
        authService = new AuthService(userRepository, emailNotifications);
    }

    @AfterEach
    void tearDown() {
        data.useremail = null;
    }

    @Test
    void authenticatesHashedAndLegacyAccountsAndRejectsBadCredentials() {
        String hash = BCrypt.hashpw("Secret1!", BCrypt.gensalt());
        when(userRepository.findByEmail("hashed@gym.com"))
                .thenReturn(Optional.of(new User("Admin", "hashed@gym.com", hash)));
        when(userRepository.findByEmail("legacy@gym.com"))
                .thenReturn(Optional.of(new User("Legacy", "legacy@gym.com", "Plain123")));
        when(userRepository.findByEmail("missing@gym.com")).thenReturn(Optional.empty());

        assertThat(authService.authenticate("  hashed@gym.com ", "Secret1!")).isTrue();
        assertThat(data.useremail).isEqualTo("hashed@gym.com");

        data.useremail = null;
        assertThat(authService.authenticate("legacy@gym.com", "Plain123")).isTrue();
        assertThat(data.useremail).isEqualTo("legacy@gym.com");

        data.useremail = null;
        assertThat(authService.authenticate("hashed@gym.com", "WrongPass")).isFalse();
        assertThat(authService.authenticate("missing@gym.com", "Secret1!")).isFalse();
        assertThat(authService.authenticate(" ", "Secret1!")).isFalse();
        assertThat(authService.authenticate("hashed@gym.com", "")).isFalse();
        assertThat(data.useremail).isNull();
    }

    @Test
    void registersNewUserWithBCryptHashAndSendsWelcomeOnlyOnSuccess() {
        when(userRepository.save(any(User.class))).thenReturn(true, false);

        assertThat(authService.register(new SignupDTO("  Sam  ", " sam@gym.com ", "MyPass99"))).isTrue();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("Sam");
        assertThat(captor.getValue().getEmail()).isEqualTo("sam@gym.com");
        assertThat(BCrypt.checkpw("MyPass99", captor.getValue().getPassword())).isTrue();
        verify(emailNotifications).sendWelcome("sam@gym.com", "Sam");

        assertThat(authService.register(new SignupDTO("Sam", "sam@gym.com", "MyPass99"))).isFalse();
        verify(emailNotifications, org.mockito.Mockito.times(1)).sendWelcome(anyString(), anyString());
    }

    @Test
    void changesPasswordOnlyWhenCurrentPasswordMatchesAndNewPasswordDiffers() {
        User existing = new User("Lina", "lina@gym.com", BCrypt.hashpw("OldPass", BCrypt.gensalt()));
        when(userRepository.findByEmail("lina@gym.com")).thenReturn(Optional.of(existing));
        when(userRepository.replacePassword(any(User.class), anyString())).thenReturn(true);

        assertThat(authService.changePassword("lina@gym.com", "OldPass", "OldPass")).isFalse();
        assertThat(authService.changePassword("lina@gym.com", "WrongOld", "NewPass")).isFalse();
        assertThat(authService.changePassword("lina@gym.com", "OldPass", "   ")).isFalse();
        verify(userRepository, never()).replacePassword(any(), anyString());

        assertThat(authService.changePassword("lina@gym.com", "OldPass", "NewPass")).isTrue();
        verify(emailNotifications).sendPasswordUpdated("lina@gym.com", "Lina");
    }

    @Test
    void rejectsNullDependenciesAndNullSignupDto() {
        assertThatThrownBy(() -> new AuthService(null, emailNotifications)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new AuthService(userRepository, null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> authService.register((SignupDTO) null)).isInstanceOf(ValidationException.class);
    }

    @Test
    void usesInjectedNotificationSenderAndPasswordEncoderAbstractions() {
        NotificationSender sender = org.mockito.Mockito.mock(NotificationSender.class);
        PasswordEncoder encoder = org.mockito.Mockito.mock(PasswordEncoder.class);
        AuthService customAuth = new AuthService(userRepository, sender, encoder);

        when(encoder.encode("RawSecret")).thenReturn("ENCODED(RawSecret)");
        when(userRepository.save(any(User.class))).thenReturn(true);
        when(userRepository.findByEmail("zayd@gym.com"))
                .thenReturn(Optional.of(new User("Zayd", "zayd@gym.com", "ENCODED(RawSecret)")));
        when(encoder.matches("RawSecret", "ENCODED(RawSecret)")).thenReturn(true);

        assertThat(customAuth.register(new SignupDTO("Zayd", "zayd@gym.com", "RawSecret"))).isTrue();
        verify(encoder).encode("RawSecret");
        verify(sender).sendWelcome("zayd@gym.com", "Zayd");

        assertThat(customAuth.authenticate("zayd@gym.com", "RawSecret")).isTrue();
        verify(encoder).matches("RawSecret", "ENCODED(RawSecret)");
        assertThatThrownBy(() -> new AuthService(userRepository, sender, null)).isInstanceOf(ValidationException.class);
    }
}
