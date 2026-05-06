package kz.testing.dao;

import kz.testing.model.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** tests кестесіне DAO. */
public class TestDao {
    public int create(Test test) throws SQLException {
        String sql = "INSERT INTO tests(title,description,time_limit_minutes,teacher_id) VALUES(?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, test.getTitle());
            ps.setString(2, test.getDescription());
            ps.setInt(3, test.getTimeLimitMinutes());
            ps.setInt(4, test.getTeacherId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    public void update(Test test) throws SQLException {
        String sql = "UPDATE tests SET title=?, description=?, time_limit_minutes=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, test.getTitle());
            ps.setString(2, test.getDescription());
            ps.setInt(3, test.getTimeLimitMinutes());
            ps.setInt(4, test.getId());
            ps.executeUpdate();
        }
    }

    public List<Test> findAll() throws SQLException {
        List<Test> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM tests ORDER BY id DESC")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /**
     * Доступные студенту тесты:
     * 1) тесты без назначений считаются общими;
     * 2) тесты, назначенные студенту лично;
     * 3) тесты, назначенные группе, где состоит студент.
     */
    public List<Test> findAvailableForStudent(int studentId) throws SQLException {
        String sql = """
                SELECT DISTINCT t.*
                FROM tests t
                LEFT JOIN test_assignments ta_all ON ta_all.test_id = t.id
                LEFT JOIN test_assignments ta_student ON ta_student.test_id = t.id AND ta_student.student_id = ?
                LEFT JOIN test_assignments ta_group ON ta_group.test_id = t.id
                    AND ta_group.group_id IN (SELECT group_id FROM group_students WHERE student_id = ?)
                WHERE ta_all.id IS NULL OR ta_student.id IS NOT NULL OR ta_group.id IS NOT NULL
                ORDER BY t.id DESC
                """;
        List<Test> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Test> findByTeacher(int teacherId) throws SQLException {
        List<Test> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM tests WHERE teacher_id=? ORDER BY id DESC")) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<Test> findById(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM tests WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM tests WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Test map(ResultSet rs) throws SQLException {
        return new Test(rs.getInt("id"), rs.getString("title"), rs.getString("description"), rs.getInt("time_limit_minutes"), rs.getInt("teacher_id"));
    }
}
