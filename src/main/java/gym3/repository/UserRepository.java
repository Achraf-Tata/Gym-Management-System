package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

public class UserRepository {

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT username, email, password FROM `user` WHERE email = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(new User(
                                rs.getString("username"),
                                rs.getString("email"),
                                rs.getString("password")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch user by email: " + email, e);
        }
        return Optional.empty();
    }

    public String findUsernameByEmail(String email) {
        return findByEmail(email).map(User::getUsername).orElse(null);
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
