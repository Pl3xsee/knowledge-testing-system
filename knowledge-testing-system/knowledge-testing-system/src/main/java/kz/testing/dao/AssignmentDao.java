package kz.testing.dao;
import java.sql.*;
public class AssignmentDao {
    public void assignToGroup(int testId,int groupId,int teacherId)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO test_assignments(test_id,group_id,assigned_by) VALUES(?,?,?)")){ps.setInt(1,testId);ps.setInt(2,groupId);ps.setInt(3,teacherId);ps.executeUpdate();}}
    public void assignToStudent(int testId,int studentId,int teacherId)throws SQLException{try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO test_assignments(test_id,student_id,assigned_by) VALUES(?,?,?)")){ps.setInt(1,testId);ps.setInt(2,studentId);ps.setInt(3,teacherId);ps.executeUpdate();}}
}
