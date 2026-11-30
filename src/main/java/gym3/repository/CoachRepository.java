package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.model.coachData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CoachRepository {

    public List<coachData> findAll() {
        List<coachData> coaches = new ArrayList<>();
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    coaches.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch coaches", e);
        }
        return coaches;
    }

    public Optional<coachData> findById(String coachId) {
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach WHERE coachid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, coachId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch coach with id: " + coachId, e);
        }
        return Optional.empty();
    }

    public boolean save(coachData coach) {
        String sql = "INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, coach.getCoachid());
                ps.setString(2, coach.getName());
                ps.setString(3, coach.getAddress());
                ps.setString(4, coach.getGender());
                ps.setString(5, coach.getPhone());
                ps.setString(6, coach.getStatus());
                ps.setString(7, coach.getPicture() != null ? coach.getPicture() : "");
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert coach", e);
        }
    }

    public boolean update(coachData coach) {
        String sql = "UPDATE coach SET name = ?, address = ?, gender = ?, phone = ?, status = ?, picture = ? WHERE coachid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, coach.getName());
                ps.setString(2, coach.getAddress());
                ps.setString(3, coach.getGender());
                ps.setString(4, coach.getPhone());
                ps.setString(5, coach.getStatus());
                ps.setString(6, coach.getPicture() != null ? coach.getPicture() : "");
                ps.setString(7, coach.getCoachid());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update coach", e);
        }
    }

    public boolean deleteById(String coachId) {
        String sql = "DELETE FROM coach WHERE coachid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, coachId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete coach with id: " + coachId, e);
        }
    }

    public int countActiveCoaches() {
        String sql = "SELECT COUNT(*) FROM coach WHERE status = 'Active'";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count active coaches", e);
        }
        return 0;
    }

    private coachData mapRow(ResultSet rs) throws SQLException {
        return new coachData(
                rs.getString("coachid"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("status"),
                rs.getString("picture")
        );
    }
}
