package kz.testing.dao;

import kz.testing.model.Group;
import kz.testing.model.Role;
import kz.testing.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** groups және group_students кестелерімен жұмыс. */
public class GroupDao {
    public int create(Group group) throws SQLException {
        String sql = "INSERT INTO groups(name,description,teacher_id) VALUES(?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, group.getName());
            ps.setString(2, group.getDescription());
            ps.setInt(3, group.getTeacherId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    public void update(Group group) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE groups SET name=?, description=? WHERE id=?")) {
            ps.setString(1, group.getName());
            ps.setString(2, group.getDescription());
            ps.setInt(3, group.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM groups WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Group> findAll() throws SQLException {
        List<Group> groups = new ArrayList<>();
        try (Connection c = Database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM groups ORDER BY name")) {
            while (rs.next()) groups.add(map(rs));
        }
        return groups;
    }

    public List<Group> findByTeacher(int teacherId) throws SQLException {
        List<Group> groups = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM groups WHERE teacher_id=? OR teacher_id IS NULL ORDER BY name")) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) groups.add(map(rs));
        }
        return groups;
    }

    public void addStudent(int groupId, int studentId) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT OR IGNORE INTO group_students(group_id,student_id) VALUES(?,?)")) {
            ps.setInt(1, groupId);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    public void removeStudent(int groupId, int studentId) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM group_students WHERE group_id=? AND student_id=?")) {
            ps.setInt(1, groupId);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    public List<User> findStudentsInGroup(int groupId) throws SQLException {
        List<User> students = new ArrayList<>();
        String sql = "SELECT u.* FROM users u JOIN group_students gs ON gs.student_id=u.id WHERE gs.group_id=? ORDER BY u.full_name";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"), rs.getString("full_name"), Role.valueOf(rs.getString("role"))));
            }
        }
        return students;
    }

    private Group map(ResultSet rs) throws SQLException {
        return new Group(rs.getInt("id"), rs.getString("name"), rs.getString("description"), rs.getInt("teacher_id"));
    }
}
