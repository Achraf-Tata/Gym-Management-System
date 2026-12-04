package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.SignupDTO;
import gym3.model.User;
import gym3.model.data;
import gym3.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotifications;

    public AuthService() {
        this(ServiceFactory.repositories().userRepository());
    }

    public AuthService(UserRepository userRepository) {
        this(userRepository, new EmailNotificationService());
    }

    AuthService(UserRepository userRepository, EmailNotificationService emailNotifications) {
        if (userRepository == null) {
            throw new ValidationException("UserRepository cannot be null");
        }
        if (emailNotifications == null) {
            throw new ValidationException("EmailNotificationService cannot be null");
        }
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

    public boolean register(String username, String email, String password) {
        if (username == null || email == null || password == null) {
            return false;
        }
        if (username.trim().isEmpty() || email.trim().isEmpty() || password.isEmpty()) {
            return false;
        }
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        return userRepository.save(new User(username.trim(), email.trim(), hashedPassword));
    }

    public boolean register(SignupDTO signup) {
        if (signup == null) {
            throw new ValidationException("Signup details cannot be null");
        }
        if (!register(signup.username(), signup.email(), signup.password())) {
            return false;
        }
        emailNotifications.sendWelcome(signup.email().trim(), signup.username().trim());
        return true;
    }

    public boolean changePassword(String email, String currentPassword, String newPassword) {
        if (email == null || email.isBlank() || newPassword == null || newPassword.isBlank()
                || newPassword.equals(currentPassword)) {
            return false;
        }
        return updatePassword(userRepository.findByEmail(email)
                .filter(user -> checkPassword(currentPassword, user.getPassword())), newPassword);
    }

    boolean resetPassword(String email, String newPassword) {
        if (email == null || email.isBlank() || newPassword == null || newPassword.isBlank()) {
            return false;
        }
        return updatePassword(userRepository.findByEmail(email), newPassword);
    }

    private boolean updatePassword(Optional<User> account, String newPassword) {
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
            } catch (IllegalArgumentException e) {
                LOGGER.warn("Malformed password hash encountered during verification", e);
                return false;
            }
        }

        return storedPassword.equals(candidate);
    }
}
