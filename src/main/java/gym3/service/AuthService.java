package gym3.service;

import gym3.config.DatabaseConnectionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class AuthService {
    public boolean authenticate(String email, String password) throws SQLException {
        String sql = "SELECT password FROM `user` WHERE email = ?";
        try (PreparedStatement statement =
                     DatabaseConnectionManager.getInstance().getConnection().prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && password.equals(result.getString("password"));
            }
        }
    }

    public boolean register(String username, String email, String password) throws SQLException {
        String sql = "INSERT INTO `user` (username, email, password) VALUES (?, ?, ?)";
        try (PreparedStatement statement =
                     DatabaseConnectionManager.getInstance().getConnection().prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, email);
            // The current login flow reads this column as a plain-text password.
            statement.setString(3, password);
            statement.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            // Email is the primary key of the user table.
            return false;
        }
    }
}
