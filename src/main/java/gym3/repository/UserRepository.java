package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.UserProfile;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

public class UserRepository {

    private final JdbcHelper jdbcHelper;

    public UserRepository() {
        this(new JdbcHelper());
    }

    public UserRepository(JdbcHelper jdbcHelper) {
        if (jdbcHelper == null) {
            throw new ValidationException("JdbcHelper cannot be null");
        }
        this.jdbcHelper = jdbcHelper;
    }

    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT username, email, password FROM `user` WHERE email = ?";
        return jdbcHelper.queryForObject(
                sql,
                statement -> statement.setString(1, email),
                result -> new User(
                        result.getString("username"),
                        result.getString("email"),
                        result.getString("password")
                )
        );
    }

    public String findUsernameByEmail(String email) {
        return findByEmail(email).map(User::getUsername).orElse(null);
    }

    public Optional<UserProfile> findProfileByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT username, email FROM `user` WHERE email = ?";
        return jdbcHelper.queryForObject(
                sql,
                statement -> statement.setString(1, email),
                result -> new UserProfile(result.getString("username"), result.getString("email"))
        );
    }

    public boolean replacePassword(User user, String passwordHash) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Password hash cannot be blank");
        }
        String sql = "UPDATE `user` SET password = ? WHERE email = ? "
                + "AND CAST(password AS BINARY(1020)) = CAST(? AS BINARY(1020))";
        return jdbcHelper.executeUpdate(sql, statement -> {
            statement.setString(1, passwordHash);
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
        }) == 1;
    }

    public boolean delete(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM `user` WHERE email = ?";
        return jdbcHelper.executeUpdate(sql, statement -> statement.setString(1, email)) == 1;
    }

    public boolean save(User user) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        String sql = "INSERT INTO `user` (username, email, password) VALUES (?, ?, ?)";
        try {
            return jdbcHelper.executeUpdate(sql, statement -> {
                statement.setString(1, user.getUsername());
                statement.setString(2, user.getEmail());
                statement.setString(3, user.getPassword());
            }) == 1;
        } catch (DatabaseException e) {
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
                return false;
            }
            throw e;
        }
    }
}
