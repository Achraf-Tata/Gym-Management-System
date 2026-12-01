package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.model.User;
import gym3.model.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

public class UserRepository {

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT username, email, password FROM `user` WHERE email = ?";
        try (PreparedStatement statement = DatabaseConnectionManager.getInstance().getConnection().prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(new User(
                        result.getString("username"), result.getString("email"), result.getString("password")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch the account", e);
        }
    }

    public String findUsernameByEmail(String email) {
        return findByEmail(email).map(User::getUsername).orElse(null);
    }

    public Optional<UserProfile> findProfileByEmail(String email) throws SQLException {
        String sql = "SELECT username, email FROM `user` WHERE email = ?";
        Connection connection = DatabaseConnectionManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(new UserProfile(result.getString("username"), result.getString("email")))
                        : Optional.empty();
            }
        }
    }

    public boolean replacePassword(User user, String passwordHash) throws SQLException {
        // The previous password must still match exactly, including on case-insensitive MySQL collations.
        String sql = "UPDATE `user` SET password = ? WHERE email = ? "
                + "AND CAST(password AS BINARY(1020)) = CAST(? AS BINARY(1020))";
        Connection connection = DatabaseConnectionManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(String email) throws SQLException {
        Connection connection = DatabaseConnectionManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM `user` WHERE email = ?")) {
            statement.setString(1, email);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean save(User user) throws SQLException {
        String sql = "INSERT INTO `user` (username, email, password) VALUES (?, ?, ?)";
        Connection con = DatabaseConnectionManager.getInstance().getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }
}
