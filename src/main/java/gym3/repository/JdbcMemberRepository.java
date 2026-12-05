package gym3.repository;

import gym3.exception.ValidationException;
import gym3.model.IncomeSummary;
import gym3.model.domain.Member;
import gym3.model.domain.MemberStatus;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class JdbcMemberRepository implements MemberRepository {

    private static final RowMapper<Member> MEMBER_ROW_MAPPER = rs -> Member.builder()
            .memberId(rs.getString("memberid"))
            .name(rs.getString("name"))
            .databaseId(rs.getInt("id"))
            .email(rs.getString("email"))
            .address(rs.getString("address"))
            .phone(rs.getString("phone"))
            .gender(rs.getString("gender"))
            .schedule(rs.getString("schedule"))
            .startDate(toLocalDate(rs.getDate("startDate")))
            .endDate(toLocalDate(rs.getDate("endDate")))
            .price(readPrice(rs))
            .status(rs.getString("status"))
            .picture(rs.getString("picture"))
            .build();

    private final JdbcHelper jdbcHelper;

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    private static String readPrice(ResultSet row) throws SQLException {
        double price = row.getDouble("price");
        return row.wasNull() ? null : Double.toString(price);
    }

    public JdbcMemberRepository() {
        this(new JdbcHelper());
    }

    public JdbcMemberRepository(JdbcHelper jdbcHelper) {
        if (jdbcHelper == null) {
            throw new ValidationException("JdbcHelper cannot be null");
        }
        this.jdbcHelper = jdbcHelper;
    }

    @Override
    public List<Member> findAll() {
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member";
        return jdbcHelper.queryForList(sql, MEMBER_ROW_MAPPER);
    }

    @Override
    public Optional<Member> findByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, MEMBER_ROW_MAPPER, memberId);
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String sql = "SELECT 1 FROM member WHERE LOWER(TRIM(email)) = LOWER(?) LIMIT 1";
        return jdbcHelper.queryForObject(sql, row -> row.getInt(1), email.trim()).isPresent();
    }

    @Override
    public boolean save(Member member) {
        return insert(member, null);
    }

    @Override
    public boolean restore(Member member) {
        if (member == null || member.id() == null || member.id() <= 0) {
            throw new ValidationException("A stored member ID is required for restoration.");
        }
        return insert(member, member.id());
    }

    private boolean insert(Member member, Integer id) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "INSERT INTO member (id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcHelper.executeUpdate(
                sql,
                id,
                member.email(),
                member.memberId(),
                member.name(),
                member.address(),
                member.phone(),
                member.gender(),
                member.schedule(),
                toSqlDate(member.startDate()),
                toSqlDate(member.endDate()),
                member.price(),
                member.status(),
                member.picture() != null ? member.picture() : ""
        ) > 0;
    }

    @Override
    public boolean update(Member member) {
        if (member == null) {
            throw new ValidationException("Member data cannot be null");
        }
        String sql = "UPDATE member SET email = ?, name = ?, address = ?, phone = ?, gender = ?, schedule = ?, "
                + "startDate = ?, endDate = ?, price = ?, status = ?, picture = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(
                sql,
                member.email(),
                member.name(),
                member.address(),
                member.phone(),
                member.gender(),
                member.schedule(),
                toSqlDate(member.startDate()),
                toSqlDate(member.endDate()),
                member.price(),
                member.status(),
                member.picture() != null ? member.picture() : "",
                member.memberId()
        ) > 0;
    }

    @Override
    public boolean deleteByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return false;
        }
        String sql = "DELETE FROM member WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, memberId) > 0;
    }

    @Override
    public int countPaidMembers() {
        String sql = "SELECT COUNT(*) FROM member WHERE status = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getInt(1), MemberStatus.PAID.toDbValue()).orElse(0);
    }

    @Override
    public double sumPaidMemberPrices() {
        String sql = "SELECT SUM(price) FROM member WHERE status = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getDouble(1), MemberStatus.PAID.toDbValue()).orElse(0.0);
    }

    @Override
    public List<IncomeSummary> findIncomeByStartDate(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be positive");
        }
        String sql = "SELECT startDate, SUM(price) FROM member WHERE status = ? GROUP BY startDate ORDER BY startDate ASC LIMIT ?";
        return jdbcHelper.queryForList(
                sql,
                rs -> new IncomeSummary(rs.getString(1), rs.getDouble(2)),
                MemberStatus.PAID.toDbValue(),
                limit
        );
    }

    @Override
    public List<String> findMemberIdsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return List.of();
        }
        String sql = "SELECT memberid FROM member WHERE status = ?";
        return jdbcHelper.queryForList(sql, rs -> rs.getString("memberid"), status);
    }

    @Override
    public String findNameByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT name FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getString("name"), memberId).orElse(null);
    }

    @Override
    public Double findPriceByNameAndMemberId(String name, String memberId) {
        if (name == null || memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT price FROM member WHERE name = ? AND memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getDouble("price"), name, memberId).orElse(null);
    }

    @Override
    public boolean updateStatus(String memberId, String status) {
        if (memberId == null || memberId.isBlank() || status == null || status.isBlank()) {
            throw new ValidationException("Member ID and status cannot be null or blank");
        }
        String sql = "UPDATE member SET status = ? WHERE memberid = ?";
        return jdbcHelper.executeUpdate(sql, status, memberId) > 0;
    }

    @Override
    public String findEmailByMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        String sql = "SELECT email FROM member WHERE memberid = ?";
        return jdbcHelper.queryForObject(sql, rs -> rs.getString("email"), memberId).orElse(null);
    }
}
