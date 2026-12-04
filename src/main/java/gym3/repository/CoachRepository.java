package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.model.domain.CoachStatus;

import java.util.List;
import java.util.Optional;

public class CoachRepository {

    private static final RowMapper<Coach> COACH_ROW_MAPPER = rs -> Coach.builder()
            .coachId(rs.getString("coachid"))
            .name(rs.getString("name"))
            .address(rs.getString("address"))
            .gender(rs.getString("gender"))
            .phone(rs.getString("phone"))
            .status(rs.getString("status"))
            .picture(rs.getString("picture"))
            .build();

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

    public List<Coach> findAll() {
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach";
        return jdbcHelper.queryForList(sql, COACH_ROW_MAPPER);
    }

    public Optional<Coach> findById(String coachId) {
        if (coachId == null || coachId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT coachid, name, address, gender, phone, status, picture FROM coach WHERE coachid = ?";
        return jdbcHelper.queryForObject(sql, COACH_ROW_MAPPER, coachId);
    }

    public boolean save(Coach coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "INSERT INTO coach (coachid, name, address, gender, phone, status, picture) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(
                sql,
                coach.coachId(),
                coach.name(),
                coach.address(),
                coach.gender(),
                coach.phone(),
                coach.status(),
                coach.picture() != null ? coach.picture() : ""
        ) > 0;
    }

    public boolean update(Coach coach) {
        if (coach == null) {
            throw new ValidationException("Coach data cannot be null");
        }
        String sql = "UPDATE coach SET name = ?, address = ?, gender = ?, phone = ?, status = ?, picture = ? WHERE coachid = ?";
        return jdbcHelper.executeUpdate(
                sql,
                coach.name(),
                coach.address(),
                coach.gender(),
                coach.phone(),
                coach.status(),
                coach.picture() != null ? coach.picture() : "",
                coach.coachId()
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
        String sql = "SELECT COUNT(*) FROM coach WHERE status = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getInt(1), CoachStatus.ACTIVE.toDbValue()).orElse(0);
    }
}
