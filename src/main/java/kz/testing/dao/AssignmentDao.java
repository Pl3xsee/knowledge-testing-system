package kz.testing.dao;

import java.sql.*;

/** Тесттерді топтарға немесе жеке студенттерге тағайындау DAO. */
public class AssignmentDao {
    public void assignToGroup(int testId, int groupId, int teacherId) throws SQLException {
        String sql = "INSERT INTO test_assignments(test_id,group_id,assigned_by) VALUES(?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, testId);
            ps.setInt(2, groupId);
            ps.setInt(3, teacherId);
            ps.executeUpdate();
        }
    }

    public void assignToStudent(int testId, int studentId, int teacherId) throws SQLException {
        String sql = "INSERT INTO test_assignments(test_id,student_id,assigned_by) VALUES(?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, testId);
            ps.setInt(2, studentId);
            ps.setInt(3, teacherId);
            ps.executeUpdate();
        }
    }

    public boolean hasAnyAssignment(int testId) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT 1 FROM test_assignments WHERE test_id=? LIMIT 1")) {
            ps.setInt(1, testId);
            return ps.executeQuery().next();
        }
    }

    public void clearAssignments(int testId) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM test_assignments WHERE test_id=?")) {
            ps.setInt(1, testId);
            ps.executeUpdate();
        }
    }
}
