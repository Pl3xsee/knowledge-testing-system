package kz.testing.dao;

import kz.testing.model.ResultRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** results кестесіне DAO. Исправлена SQL-сборка: WHERE должен идти до GROUP BY. */
public class ResultDao {
    public void create(int userId, int testId, int score, int total) throws SQLException {
        double pct = total == 0 ? 0 : score * 100.0 / total;
        String sql = "INSERT INTO results(user_id,test_id,score,total_questions,percentage) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, testId);
            ps.setInt(3, score);
            ps.setInt(4, total);
            ps.setDouble(5, pct);
            ps.executeUpdate();
        }
    }

    public List<ResultRow> byStudent(int userId) throws SQLException {
        String sql = selectBase()
                + " WHERE r.user_id=? "
                + " GROUP BY r.id "
                + " ORDER BY r.finished_at DESC";
        List<ResultRow> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<ResultRow> byGroupAndSearch(Integer groupId, String search) throws SQLException {
        String s = "%" + (search == null ? "" : search.trim()) + "%";

        StringBuilder sql = new StringBuilder(selectBase());

        if (groupId != null && groupId > 0) {
            sql.append(" JOIN group_students gs_filter ON gs_filter.student_id=u.id AND gs_filter.group_id=? ");
        }

        sql.append(" WHERE (u.full_name LIKE ? OR u.username LIKE ? OR t.title LIKE ? OR IFNULL(g.name,'') LIKE ?) ");
        sql.append(" GROUP BY r.id ");
        sql.append(" ORDER BY g.name, u.full_name, r.finished_at DESC");

        List<ResultRow> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int index = 1;
            if (groupId != null && groupId > 0) {
                ps.setInt(index++, groupId);
            }
            ps.setString(index++, s);
            ps.setString(index++, s);
            ps.setString(index++, s);
            ps.setString(index, s);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<ResultRow> all() throws SQLException {
        String sql = selectBase()
                + " GROUP BY r.id "
                + " ORDER BY r.finished_at DESC";
        List<ResultRow> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private String selectBase() {
        return "SELECT r.*, " +
                "u.full_name student_name, " +
                "u.username username, " +
                "IFNULL(GROUP_CONCAT(DISTINCT g.name),'') group_name, " +
                "t.title test_title " +
                "FROM results r " +
                "JOIN users u ON u.id=r.user_id " +
                "JOIN tests t ON t.id=r.test_id " +
                "LEFT JOIN group_students gs ON gs.student_id=u.id " +
                "LEFT JOIN groups g ON g.id=gs.group_id ";
    }

    private ResultRow map(ResultSet rs) throws SQLException {
        ResultRow r = new ResultRow();
        r.id = rs.getInt("id");
        r.studentName = rs.getString("student_name");
        r.username = rs.getString("username");
        r.groupName = rs.getString("group_name");
        r.testTitle = rs.getString("test_title");
        r.score = rs.getInt("score");
        r.total = rs.getInt("total_questions");
        r.percentage = rs.getDouble("percentage");
        r.finishedAt = rs.getString("finished_at");
        return r;
    }
}
