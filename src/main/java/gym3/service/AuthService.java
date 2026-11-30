package gym3.service;

import gym3.model.User;
import gym3.model.data;
import gym3.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this(new UserRepository());
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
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

    private boolean checkPassword(String candidate, String storedPassword) {
        if (storedPassword == null) {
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
