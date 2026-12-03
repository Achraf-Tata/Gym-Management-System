package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.coachData;

import java.util.List;
import java.util.Optional;

public class CoachRepository {

    private static final RowMapper<coachData> COACH_ROW_MAPPER = rs -> new coachData(
            rs.getString("coachid"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getString("gender"),
            rs.getString("phone"),
            rs.getString("status"),
            rs.getString("picture")
    );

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
        return jdbcHelper.queryForList(sql, COACH_ROW_MAPPER);
    }

    public Optional<coachData> findById(String coachId) {
        if (coachId == null || coachId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach WHERE coachid = ?";
        return jdbcHelper.queryForObject(sql, COACH_ROW_MAPPER, coachId);
    }

    public boolean save(coachData coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(
                sql,
                coach.getCoachid(),
                coach.getName(),
                coach.getAddress(),
                coach.getGender(),
                coach.getPhone(),
                coach.getStatus(),
                coach.getPicture() != null ? coach.getPicture() : ""
        ) > 0;
    }

    public boolean update(coachData coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "UPDATE coach SET name = ?, address = ?, gender = ?, phone = ?, status = ?, picture = ? WHERE coachid = ?";
        return jdbcHelper.executeUpdate(
                sql,
                coach.getName(),
                coach.getAddress(),
                coach.getGender(),
                coach.getPhone(),
                coach.getStatus(),
                coach.getPicture() != null ? coach.getPicture() : "",
                coach.getCoachid()
        ) > 0;
    }

    public boolean deleteById(String coachId) {
        if (coachId == null || coachId.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM coach WHERE coachid = ?";
        return jdbcHelper.executeUpdate(sql, coachId) > 0;
    }

    public int countActiveCoaches() {
        String sql = "SELECT COUNT(*) FROM coach WHERE status = 'Active'";
        return jdbcHelper.queryForObject(sql, rs -> rs.getInt(1)).orElse(0);
    }
}
