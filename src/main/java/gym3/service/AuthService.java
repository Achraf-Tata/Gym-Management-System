package gym3.service;

import gym3.model.SignupDTO;
import gym3.model.User;
import gym3.model.data;
import gym3.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotifications;

    public AuthService() {
        this(new UserRepository());
    }

    public AuthService(UserRepository userRepository) {
        this(userRepository, new EmailNotificationService());
    }

    AuthService(UserRepository userRepository, EmailNotificationService emailNotifications) {
        this.userRepository = userRepository;
        this.emailNotifications = emailNotifications;
    }

    public boolean authenticate(String email, String plainPassword) {
        if (email == null || plainPassword == null || email.trim().isEmpty() || plainPassword.isEmpty()) {
            return false;
        }

        Optional<User> userOptional = userRepository.findByEmail(email.trim());
        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();
        if (checkPassword(plainPassword, user.getPassword())) {
            data.useremail = user.getEmail();
            return true;
        }

        return false;
    }

    public boolean register(String username, String email, String password) throws SQLException {
        if (username == null || email == null || password == null) {
            return false;
        }
        if (username.trim().isEmpty() || email.trim().isEmpty() || password.isEmpty()) {
            return false;
        }
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        return userRepository.save(new User(username.trim(), email.trim(), hashedPassword));
    }

    public boolean register(SignupDTO signup) throws SQLException {
        if (!register(signup.username(), signup.email(), signup.password())) {
            return false;
        }
        emailNotifications.sendWelcome(signup.email().trim(), signup.username().trim());
        return true;
    }

    public boolean changePassword(String email, String currentPassword, String newPassword) throws SQLException {
        if (newPassword == null || newPassword.isBlank() || newPassword.equals(currentPassword)) {
            return false;
        }
        return updatePassword(userRepository.findByEmail(email)
                .filter(user -> checkPassword(currentPassword, user.getPassword())), newPassword);
    }

    boolean resetPassword(String email, String newPassword) throws SQLException {
        return updatePassword(userRepository.findByEmail(email), newPassword);
    }

    private boolean updatePassword(Optional<User> account, String newPassword) throws SQLException {
        if (account.isEmpty()) {
            return false;
        }
        User user = account.get();
        if (!userRepository.replacePassword(user, BCrypt.hashpw(newPassword, BCrypt.gensalt()))) {
            return false;
        }
        emailNotifications.sendPasswordUpdated(user.getEmail(), user.getUsername());
        return true;
    }

    private boolean checkPassword(String candidate, String storedPassword) {
        if (candidate == null || storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            try {
                return BCrypt.checkpw(candidate, storedPassword);
            } catch (Exception ignored) {
            }
        }

        return storedPassword.equals(candidate);
    }
}
