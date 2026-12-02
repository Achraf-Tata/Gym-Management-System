package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.coachData;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CoachRepository {

    private final JdbcHelper jdbcHelper;

    public CoachRepository() {
        this(new JdbcHelper());
    }

    public CoachRepository(JdbcHelper jdbcHelper) {
        if (jdbcHelper == null) {
            throw new ValidationException("JdbcHelper cannot be null");
        }
        this.jdbcHelper = jdbcHelper;
    }

    public List<coachData> findAll() {
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach";
        return jdbcHelper.queryForList(sql, null, this::mapRow);
    }

    public Optional<coachData> findById(String coachId) {
        if (coachId == null || coachId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach WHERE coachid = ?";
        return jdbcHelper.queryForObject(sql, ps -> ps.setString(1, coachId), this::mapRow);
    }

    public boolean save(coachData coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(sql, ps -> {
            ps.setString(1, coach.getCoachid());
            ps.setString(2, coach.getName());
            ps.setString(3, coach.getAddress());
            ps.setString(4, coach.getGender());
            ps.setString(5, coach.getPhone());
            ps.setString(6, coach.getStatus());
            ps.setString(7, coach.getPicture() != null ? coach.getPicture() : "");
        }) > 0;
    }

    public boolean update(coachData coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "UPDATE coach SET name = ?, address = ?, gender = ?, phone = ?, status = ?, picture = ? WHERE coachid = ?";
        return jdbcHelper.executeUpdate(sql, ps -> {
            ps.setString(1, coach.getName());
            ps.setString(2, coach.getAddress());
            ps.setString(3, coach.getGender());
            ps.setString(4, coach.getPhone());
            ps.setString(5, coach.getStatus());
            ps.setString(6, coach.getPicture() != null ? coach.getPicture() : "");
            ps.setString(7, coach.getCoachid());
        }) > 0;
    }

    public boolean deleteById(String coachId) {
        if (coachId == null || coachId.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM coach WHERE coachid = ?";
        return jdbcHelper.executeUpdate(sql, ps -> ps.setString(1, coachId)) > 0;
    }

    public int countActiveCoaches() {
        String sql = "SELECT COUNT(*) FROM coach WHERE status = 'Active'";
        return jdbcHelper.queryForObject(sql, null, rs -> rs.getInt(1)).orElse(0);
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
