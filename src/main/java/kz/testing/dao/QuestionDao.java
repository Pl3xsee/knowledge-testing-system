package kz.testing.dao;

import kz.testing.model.Question;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** questions кестесіне DAO. */
public class QuestionDao {
    public int create(Question q) throws SQLException {
        String sql = "INSERT INTO questions(test_id,text,option_a,option_b,option_c,option_d,correct_option) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindForInsert(ps, q);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    public void update(Question q) throws SQLException {
        String sql = "UPDATE questions SET text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, q.getText());
            ps.setString(2, q.getOptions()[0]);
            ps.setString(3, q.getOptions()[1]);
            ps.setString(4, q.getOptions()[2]);
            ps.setString(5, q.getOptions()[3]);
            ps.setInt(6, q.getCorrectOption());
            ps.setInt(7, q.getId());
            ps.executeUpdate();
        }
    }

    public Optional<Question> findById(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM questions WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        }
    }

    public List<Question> findByTest(int testId) throws SQLException {
        List<Question> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM questions WHERE test_id=? ORDER BY id")) {
            ps.setInt(1, testId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM questions WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindForInsert(PreparedStatement ps, Question q) throws SQLException {
        ps.setInt(1, q.getTestId());
        ps.setString(2, q.getText());
        ps.setString(3, q.getOptions()[0]);
        ps.setString(4, q.getOptions()[1]);
        ps.setString(5, q.getOptions()[2]);
        ps.setString(6, q.getOptions()[3]);
        ps.setInt(7, q.getCorrectOption());
    }

    private Question map(ResultSet rs) throws SQLException {
        return new Question(rs.getInt("id"), rs.getInt("test_id"), rs.getString("text"), rs.getString("option_a"), rs.getString("option_b"), rs.getString("option_c"), rs.getString("option_d"), rs.getInt("correct_option"));
    }
}
