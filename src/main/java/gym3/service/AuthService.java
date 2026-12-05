package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.SignupDTO;
import gym3.model.User;
import gym3.model.data;
import gym3.repository.UserRepository;
import gym3.service.notification.NotificationChannel;
import gym3.service.notification.NotificationFactory;
import gym3.service.notification.NotificationSender;
import gym3.service.security.BCryptPasswordEncoder;
import gym3.service.security.PasswordEncoder;

import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;
    private final NotificationSender notificationSender;
    private final PasswordEncoder passwordEncoder;

    public AuthService() {
        this(ServiceFactory.repositories().userRepository());
    }

    public AuthService(UserRepository userRepository) {
        this(userRepository, new NotificationFactory().create(NotificationChannel.EMAIL));
    }

    public AuthService(UserRepository userRepository, NotificationSender notificationSender) {
        this(userRepository, notificationSender, new BCryptPasswordEncoder());
    }

    public AuthService(UserRepository userRepository, NotificationSender notificationSender, PasswordEncoder passwordEncoder) {
        if (userRepository == null) {
            throw new ValidationException("UserRepository cannot be null");
        }
        if (notificationSender == null) {
            throw new ValidationException("NotificationSender cannot be null");
        }
        if (passwordEncoder == null) {
            throw new ValidationException("PasswordEncoder cannot be null");
        }
        this.userRepository = userRepository;
        this.notificationSender = notificationSender;
        this.passwordEncoder = passwordEncoder;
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
        String hashedPassword = passwordEncoder.encode(password);
        return userRepository.save(new User(username.trim(), email.trim(), hashedPassword));
    }

    public boolean register(SignupDTO signup) {
        if (signup == null) {
            throw new ValidationException("Signup details cannot be null");
        }
        if (!register(signup.username(), signup.email(), signup.password())) {
            return false;
        }
        notificationSender.sendWelcome(signup.email().trim(), signup.username().trim());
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
        if (!userRepository.replacePassword(user, passwordEncoder.encode(newPassword))) {
            return false;
        }
        notificationSender.sendPasswordUpdated(user.getEmail(), user.getUsername());
        return true;
    }

    private boolean checkPassword(String candidate, String storedPassword) {
        if (candidate == null || storedPassword == null) {
            return false;
        }
        if (BCryptPasswordEncoder.isBcryptHash(storedPassword)) {
            return passwordEncoder.matches(candidate, storedPassword);
        }
        if (passwordEncoder.matches(candidate, storedPassword)) {
            return true;
        }
        return storedPassword.equals(candidate);
    }
}
