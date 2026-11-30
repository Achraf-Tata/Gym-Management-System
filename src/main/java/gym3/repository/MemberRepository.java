package gym3.repository;

import gym3.config.DatabaseConnectionManager;
import gym3.model.memberData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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

    public List<memberData> findAll() {
        List<memberData> members = new ArrayList<>();
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch members", e);
        }
        return members;
    }

    public Optional<memberData> findByMemberId(String memberId) {
        String sql = "SELECT id, email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture FROM member WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch member with id: " + memberId, e);
        }
        return Optional.empty();
    }

    public boolean save(memberData member) {
        String sql = "INSERT INTO member (email, memberid, name, address, phone, gender, schedule, startDate, endDate, price, status, picture) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, member.getEmail());
                ps.setString(2, member.getMemberid());
                ps.setString(3, member.getName());
                ps.setString(4, member.getAddress());
                ps.setString(5, member.getPhone());
                ps.setString(6, member.getGender());
                ps.setString(7, member.getSchedule());
                ps.setString(8, member.getStartDate());
                ps.setString(9, member.getEndDate());
                ps.setString(10, member.getPrice());
                ps.setString(11, member.getStatus());
                ps.setString(12, member.getPicture() != null ? member.getPicture() : "");
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert member", e);
        }
    }

    public boolean update(memberData member) {
        String sql = "UPDATE member SET email = ?, name = ?, address = ?, phone = ?, gender = ?, schedule = ?, " +
                     "startDate = ?, endDate = ?, price = ?, status = ?, picture = ? WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, member.getEmail());
                ps.setString(2, member.getName());
                ps.setString(3, member.getAddress());
                ps.setString(4, member.getPhone());
                ps.setString(5, member.getGender());
                ps.setString(6, member.getSchedule());
                ps.setString(7, member.getStartDate());
                ps.setString(8, member.getEndDate());
                ps.setString(9, member.getPrice());
                ps.setString(10, member.getStatus());
                ps.setString(11, member.getPicture() != null ? member.getPicture() : "");
                ps.setString(12, member.getMemberid());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update member", e);
        }
    }

    public boolean deleteByMemberId(String memberId) {
        String sql = "DELETE FROM member WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, memberId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete member with id: " + memberId, e);
        }
    }

    public int countPaidMembers() {
        String sql = "SELECT COUNT(*) FROM member WHERE status = 'Paid'";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count paid members", e);
        }
        return 0;
    }

    public double sumPaidMemberPrices() {
        String sql = "SELECT SUM(price) FROM member WHERE status = 'Paid'";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to calculate sum of paid member prices", e);
        }
        return 0.0;
    }

    public List<IncomeSummary> findIncomeByStartDate(int limit) {
        List<IncomeSummary> list = new ArrayList<>();
        String sql = "SELECT startDate, SUM(price) FROM member WHERE status = 'Paid' GROUP BY startDate ORDER BY startDate ASC LIMIT ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new IncomeSummary(rs.getString(1), rs.getDouble(2)));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch income chart data", e);
        }
        return list;
    }

    public List<String> findMemberIdsByStatus(String status) {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT memberid FROM member WHERE status = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getString("memberid"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch member ids by status", e);
        }
        return ids;
    }

    public String findNameByMemberId(String memberId) {
        String sql = "SELECT name FROM member WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("name");
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch member name", e);
        }
        return null;
    }

    public Double findPriceByNameAndMemberId(String name, String memberId) {
        String sql = "SELECT price FROM member WHERE name = ? AND memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getDouble("price");
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch member price", e);
        }
        return null;
    }

    public boolean updateStatus(String memberId, String status) {
        String sql = "UPDATE member SET status = ? WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setString(2, memberId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update member status", e);
        }
    }

    public String findEmailByMemberId(String memberId) {
        String sql = "SELECT email FROM member WHERE memberid = ?";

        try {
            Connection con = DatabaseConnectionManager.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("email");
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch member email", e);
        }
        return null;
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
