package kz.testing.dao;

import kz.testing.model.Result;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** results кестесіне DAO. */
public class ResultDao {
    public int create(Result result) throws SQLException {
        String sql = "INSERT INTO results(user_id,test_id,score,total,percentage) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, result.getUserId());
            ps.setInt(2, result.getTestId());
            ps.setInt(3, result.getScore());
            ps.setInt(4, result.getTotal());
            ps.setDouble(5, result.getPercentage());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    public List<Result> findByStudent(int userId) throws SQLException {
        return query("WHERE r.user_id=?", userId);
    }

    public List<Result> findAll() throws SQLException {
        return query("", null);
    }

    private List<Result> query(String where, Integer param) throws SQLException {
        List<Result> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name student_name, u.username student_username, t.title test_title, " +
                "COALESCE(GROUP_CONCAT(DISTINCT g.name), 'Топ жоқ') group_name " +
                "FROM results r " +
                "JOIN users u ON u.id=r.user_id " +
                "JOIN tests t ON t.id=r.test_id " +
                "LEFT JOIN group_students gs ON gs.student_id=u.id " +
                "LEFT JOIN groups g ON g.id=gs.group_id " + where +
                " GROUP BY r.id ORDER BY r.id DESC";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Result map(ResultSet rs) throws SQLException {
        Result r = new Result();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setTestId(rs.getInt("test_id"));
        r.setStudentName(rs.getString("student_name"));
        r.setStudentUsername(rs.getString("student_username"));
        r.setGroupName(rs.getString("group_name"));
        r.setTestTitle(rs.getString("test_title"));
        r.setScore(rs.getInt("score"));
        r.setTotal(rs.getInt("total"));
        r.setPercentage(rs.getDouble("percentage"));
        r.setFinishedAt(rs.getString("finished_at"));
        return r;
    }
}
