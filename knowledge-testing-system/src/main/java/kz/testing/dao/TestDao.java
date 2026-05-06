package kz.testing.dao;
import kz.testing.model.Test; import java.sql.*; import java.util.*;
public class TestDao {
    public int create(Test t)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO tests(title,description,time_limit_minutes,teacher_id) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setString(1,t.getTitle());ps.setString(2,t.getDescription());ps.setInt(3,t.getTimeLimitMinutes());ps.setInt(4,t.getTeacherId());ps.executeUpdate();ResultSet rs=ps.getGeneratedKeys();return rs.next()?rs.getInt(1):0;}}
    public void update(Test t)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE tests SET title=?,description=?,time_limit_minutes=? WHERE id=?")){ps.setString(1,t.getTitle());ps.setString(2,t.getDescription());ps.setInt(3,t.getTimeLimitMinutes());ps.setInt(4,t.getId());ps.executeUpdate();}}
    public void delete(int id)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("DELETE FROM tests WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}}
    public Optional<Test> findById(int id)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(base()+" WHERE t.id=? GROUP BY t.id")){ps.setInt(1,id);ResultSet rs=ps.executeQuery();return rs.next()?Optional.of(map(rs)):Optional.empty();}}
    public java.util.List<Test> findByTeacher(int teacherId)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(base()+" WHERE t.teacher_id=? GROUP BY t.id ORDER BY t.id DESC")){ps.setInt(1,teacherId);ResultSet rs=ps.executeQuery();return list(rs);}}
    public java.util.List<Test> findAll()throws SQLException{try(Connection c=Database.getConnection();Statement st=c.createStatement();ResultSet rs=st.executeQuery(base()+" GROUP BY t.id ORDER BY t.id DESC")){return list(rs);}}
    public java.util.List<Test> findAvailableForStudent(int studentId)throws SQLException{
        String sql=base()+" WHERE NOT EXISTS(SELECT 1 FROM test_assignments a WHERE a.test_id=t.id) OR t.id IN (SELECT test_id FROM test_assignments WHERE student_id=?) OR t.id IN (SELECT a.test_id FROM test_assignments a JOIN group_students gs ON gs.group_id=a.group_id WHERE gs.student_id=?) GROUP BY t.id ORDER BY t.id DESC";
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,studentId);ps.setInt(2,studentId);ResultSet rs=ps.executeQuery();return list(rs);}
    }
    private String base(){return "SELECT t.*,u.full_name teacher_name,COUNT(q.id) question_count FROM tests t JOIN users u ON u.id=t.teacher_id LEFT JOIN questions q ON q.test_id=t.id";}
    private java.util.List<Test> list(ResultSet rs)throws SQLException{java.util.List<Test> a=new ArrayList<>();while(rs.next())a.add(map(rs));return a;}
    private Test map(ResultSet rs)throws SQLException{Test t=new Test(rs.getInt("id"),rs.getString("title"),rs.getString("description"),rs.getInt("time_limit_minutes"),rs.getInt("teacher_id"));t.setTeacherName(rs.getString("teacher_name"));t.setQuestionCount(rs.getInt("question_count"));t.setCreatedAt(rs.getString("created_at"));return t;}
}
