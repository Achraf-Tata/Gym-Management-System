package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.memberData;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MemberRepository {

    public static class IncomeSummary {
        private final String date;
        private final double total;

        public IncomeSummary(String date, double total) {
            this.date = date;
            this.total = total;
        }

        public String getDate() {
            return date;
        }

        public double getTotal() {
            return total;
        }
    }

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
        return jdbcHelper.queryForList(sql, null, this::mapRow);
    }

    public Optional<memberData> findByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, ps -> ps.setString(1, memberId), this::mapRow);
    }

    public boolean save(memberData member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "INSERT INTO member (email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(sql, ps -> {
            ps.setString(1, member.getEmail());
            ps.setString(2, member.getMemberid());
            setCommonFields(ps, member, 3);
        }) > 0;
    }

    public boolean update(memberData member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "UPDATE member SET email = ?, name = ?, address = ?, phone = ?, gender = ?, schedule = ?, "
                + "startDate = ?, endDate = ?, price = ?, status = ?, picture = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, ps -> {
            ps.setString(1, member.getEmail());
            setCommonFields(ps, member, 2);
            ps.setString(12, member.getMemberid());
        }) > 0;
    }

    public boolean deleteByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM member WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, ps -> ps.setString(1, memberId)) > 0;
    }

    public int countPaidMembers() {
        String sql = "SELECT COUNT(*) FROM member WHERE status = 'Paid'";
        return jdbcHelper.queryForObject(sql, null, rs -> rs.getInt(1)).orElse(0);
    }

    public double sumPaidMemberPrices() {
        String sql = "SELECT SUM(price) FROM member WHERE status = 'Paid'";
        return jdbcHelper.queryForObject(sql, null, rs -> rs.getDouble(1)).orElse(0.0);
    }

    public List<IncomeSummary> findIncomeByStartDate(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive");
        }
        String sql = "SELECT startDate, SUM(price) FROM member WHERE status = 'Paid' GROUP BY startDate ORDER BY startDate ASC LIMIT ?";
        return jdbcHelper.queryForList(
                sql,
                ps -> ps.setInt(1, limit),
                rs -> new IncomeSummary(rs.getString(1), rs.getDouble(2))
        );
    }

    public List<String> findMemberIdsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return List.of();
        }
        String sql = "SELECT memberid FROM member WHERE status = ?";
        return jdbcHelper.queryForList(sql, ps -> ps.setString(1, status), rs -> rs.getString("memberid"));
    }

    public String findNameByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT name FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, ps -> ps.setString(1, memberId), rs -> rs.getString("name"))
                .orElse(null);
    }

    public Double findPriceByNameAndMemberId(String name, String memberId) {
        if (name == null || memberId == null) {
            return null;
        }
        String sql = "SELECT price FROM member WHERE name = ? AND memberid = ?";
        return jdbcHelper.queryForObject(
                sql,
                ps -> {
                    ps.setString(1, name);
                    ps.setString(2, memberId);
                },
                rs -> rs.getDouble("price")
        ).orElse(null);
    }

    public boolean updateStatus(String memberId, String status) {
        if (memberId == null || memberId.isBlank() || status == null || status.isBlank()) {
            throw new ValidationException("Member ID and status cannot be null or blank");
        }
        String sql = "UPDATE member SET status = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, ps -> {
            ps.setString(1, status);
            ps.setString(2, memberId);
        }) > 0;
    }

    public String findEmailByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT email FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, ps -> ps.setString(1, memberId), rs -> rs.getString("email"))
                .orElse(null);
    }

    private void setCommonFields(PreparedStatement ps, memberData member, int startIndex) throws SQLException {
        ps.setString(startIndex, member.getName());
        ps.setString(startIndex + 1, member.getAddress());
        ps.setString(startIndex + 2, member.getPhone());
        ps.setString(startIndex + 3, member.getGender());
        ps.setString(startIndex + 4, member.getSchedule());
        ps.setString(startIndex + 5, member.getStartDate());
        ps.setString(startIndex + 6, member.getEndDate());
        ps.setString(startIndex + 7, member.getPrice());
        ps.setString(startIndex + 8, member.getStatus());
        ps.setString(startIndex + 9, member.getPicture() != null ? member.getPicture() : "");
    }

    private memberData mapRow(ResultSet rs) throws SQLException {
        return new memberData(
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
    }
}
