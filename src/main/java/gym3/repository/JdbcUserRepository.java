package gym3.repository;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.User;
import gym3.model.domain.Admin;

import java.util.Optional;

public final class JdbcUserRepository implements UserRepository {

    private static final RowMapper<User> USER_ROW_MAPPER = result -> new User(
            result.getString("username"),
            result.getString("email"),
            result.getString("password")
    );

    private static final RowMapper<Admin> PROFILE_ROW_MAPPER = result -> new Admin(
            result.getString("username"),
            result.getString("email")
    );

    private final JdbcHelper jdbcHelper;

    public JdbcUserRepository() {
        this(new JdbcHelper());
    }

    public JdbcUserRepository(JdbcHelper jdbcHelper) {
        if (jdbcHelper == null) {
            throw new ValidationException("JdbcHelper cannot be null");
        }
        this.jdbcHelper = jdbcHelper;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT username, email, password FROM `user` WHERE email = ?";
        return jdbcHelper.queryForObject(sql, USER_ROW_MAPPER, email);
    }

    @Override
    public Optional<Admin> findProfileByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT username, email FROM `user` WHERE email = ?";
        return jdbcHelper.queryForObject(sql, PROFILE_ROW_MAPPER, email);
    }

    @Override
    public boolean replacePassword(User user, String passwordHash) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Password hash cannot be blank");
        }
        String sql = "UPDATE `user` SET password = ? WHERE email = ? "
                + "AND CAST(password AS BINARY(1020)) = CAST(? AS BINARY(1020))";
        return jdbcHelper.executeUpdate(sql, passwordHash, user.getEmail(), user.getPassword()) == 1;
    }

    @Override
    public boolean delete(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM `user` WHERE email = ?";
        return jdbcHelper.executeUpdate(sql, email) == 1;
    }

    @Override
    public boolean save(User user) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        String sql = "INSERT INTO `user` (username, email, password) VALUES (?, ?, ?)";
        try {
            return jdbcHelper.executeUpdate(sql, user.getUsername(), user.getEmail(), user.getPassword()) == 1;
        } catch (DatabaseException e) {
            if (JdbcHelper.isDuplicateKey(e)) {
                return false;
            }
            throw e;
        }
    }
}
