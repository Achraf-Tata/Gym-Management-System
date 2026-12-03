package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.memberData;

import java.util.List;
import java.util.Optional;

public class MemberRepository {

    private static final RowMapper<memberData> MEMBER_ROW_MAPPER = rs -> new memberData(
            rs.getString("email"),
            rs.getInt("id"),
            rs.getString("memberid"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getString("phone"),
            rs.getString("gender"),
            rs.getString("schedule"),
            rs.getString("startDate"),
            rs.getString("endDate"),
            rs.getString("price"),
            rs.getString("status"),
            rs.getString("picture")
    );

    private final JdbcHelper jdbcHelper;

    public MemberRepository() {
        this(new JdbcHelper());
    }

    public MemberRepository(JdbcHelper jdbcHelper) {
        if (jdbcHelper == null) {
            throw new ValidationException("JdbcHelper cannot be null");
        }
        this.jdbcHelper = jdbcHelper;
    }

    public List<memberData> findAll() {
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member";
        return jdbcHelper.queryForList(sql, MEMBER_ROW_MAPPER);
    }

    public Optional<memberData> findByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, MEMBER_ROW_MAPPER, memberId);
    }

    public boolean save(memberData member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "INSERT INTO member (email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(
                sql,
                member.getEmail(),
                member.getMemberid(),
                member.getName(),
                member.getAddress(),
                member.getPhone(),
                member.getGender(),
                member.getSchedule(),
                member.getStartDate(),
                member.getEndDate(),
                member.getPrice(),
                member.getStatus(),
                member.getPicture() != null ? member.getPicture() : ""
        ) > 0;
    }

    public boolean update(memberData member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "UPDATE member SET email = ?, name = ?, address = ?, phone = ?, gender = ?, schedule = ?, "
                + "startDate = ?, endDate = ?, price = ?, status = ?, picture = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(
                sql,
                member.getEmail(),
                member.getName(),
                member.getAddress(),
                member.getPhone(),
                member.getGender(),
                member.getSchedule(),
                member.getStartDate(),
                member.getEndDate(),
                member.getPrice(),
                member.getStatus(),
                member.getPicture() != null ? member.getPicture() : "",
                member.getMemberid()
        ) > 0;
    }

    public boolean deleteByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM member WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, memberId) > 0;
    }

    public int countPaidMembers() {
        String sql = "SELECT COUNT(*) FROM member WHERE status = 'Paid'";
        return jdbcHelper.queryForObject(sql, rs -> rs.getInt(1)).orElse(0);
    }

    public double sumPaidMemberPrices() {
        String sql = "SELECT SUM(price) FROM member WHERE status = 'Paid'";
        return jdbcHelper.queryForObject(sql, rs -> rs.getDouble(1)).orElse(0.0);
    }

    public List<IncomeSummary> findIncomeByStartDate(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive");
        }
        String sql = "SELECT startDate, SUM(price) FROM member WHERE status = 'Paid' GROUP BY startDate ORDER BY startDate ASC LIMIT ?";
        return jdbcHelper.queryForList(
                sql,
                rs -> new IncomeSummary(rs.getString(1), rs.getDouble(2)),
                limit
        );
    }

    public List<String> findMemberIdsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return List.of();
        }
        String sql = "SELECT memberid FROM member WHERE status = ?";
        return jdbcHelper.queryForList(sql, rs -> rs.getString("memberid"), status);
    }

    public String findNameByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT name FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getString("name"), memberId).orElse(null);
    }

    public Double findPriceByNameAndMemberId(String name, String memberId) {
        if (name == null || memberId == null) {
            return null;
        }
        String sql = "SELECT price FROM member WHERE name = ? AND memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getDouble("price"), name, memberId).orElse(null);
    }

    public boolean updateStatus(String memberId, String status) {
        if (memberId == null || memberId.isBlank() || status == null || status.isBlank()) {
            throw new ValidationException("Member ID and status cannot be null or blank");
        }
        String sql = "UPDATE member SET status = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, status, memberId) > 0;
    }

    public String findEmailByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT email FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getString("email"), memberId).orElse(null);
    }
}
