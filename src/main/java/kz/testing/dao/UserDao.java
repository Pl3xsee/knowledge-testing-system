package kz.testing.dao;

import kz.testing.model.Role;
import kz.testing.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** users кестесіне DAO. */
public class UserDao {
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        }
    }

    public Optional<User> findById(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection c = Database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY id DESC")) {
            while (rs.next()) users.add(map(rs));
        }
        return users;
    }

    public List<User> findByRole(Role role) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE role=? ORDER BY full_name")) {
            ps.setString(1, role.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) users.add(map(rs));
        }
        return users;
    }

    public int create(User user) throws SQLException {
        String sql = "INSERT INTO users(username,password_hash,full_name,role,photo_path,notes) VALUES(?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getPhotoPath());
            ps.setString(6, user.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET username=?, full_name=?, role=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getRole().name());
            ps.setInt(4, user.getId());
            ps.executeUpdate();
        }
    }

    public void updateProfile(int id, String fullName, String photoPath, String notes) throws SQLException {
        String sql = "UPDATE users SET full_name=?, photo_path=?, notes=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, photoPath == null ? "" : photoPath);
            ps.setString(3, notes == null ? "" : notes);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void updatePassword(int id, String passwordHash) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"), rs.getString("full_name"), Role.valueOf(rs.getString("role")));
        try { user.setPhotoPath(rs.getString("photo_path")); } catch (Exception ignored) { user.setPhotoPath(""); }
        try { user.setNotes(rs.getString("notes")); } catch (Exception ignored) { user.setNotes(""); }
        return user;
    }
}
