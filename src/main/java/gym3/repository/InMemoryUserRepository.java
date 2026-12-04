package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.domain.Admin;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new HashMap<>();

    @Override
    public synchronized Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(email)).map(InMemoryUserRepository::copy);
    }

    @Override
    public Optional<Admin> findProfileByEmail(String email) {
        return findByEmail(email).map(user -> new Admin(user.getUsername(), user.getEmail()));
    }

    @Override
    public synchronized boolean replacePassword(User user, String passwordHash) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Password hash cannot be blank");
        }
        User stored = users.get(user.getEmail());
        if (stored == null || !Objects.equals(stored.getPassword(), user.getPassword())) {
            return false;
        }
        stored.setPassword(passwordHash);
        return true;
    }

    @Override
    public synchronized boolean delete(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return users.remove(email) != null;
    }

    @Override
    public synchronized boolean save(User user) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        User account = copy(user);
        if (account.getEmail() == null || account.getUsername() == null || account.getPassword() == null) {
            throw new DatabaseException("Database constraint violation");
        }
        return users.putIfAbsent(account.getEmail(), account) == null;
    }

    private static User copy(User user) {
        return new User(user.getUsername(), user.getEmail(), user.getPassword());
    }
}
