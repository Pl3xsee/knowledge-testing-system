package kz.testing.service;
import kz.testing.dao.*; import kz.testing.model.*; import kz.testing.util.*; import java.sql.*; import java.util.*;
public class GroupService {
    private final GroupDao dao=new GroupDao(); private final AssignmentDao adao=new AssignmentDao(); private final ResultDao rdao=new ResultDao();
    public java.util.List<Group> groups()throws SQLException{return dao.findAll();}
    public int createGroup(String name,String desc)throws SQLException{ValidationUtil.requireText(name,"Топ атауы");return dao.create(new Group(0,name.trim(),desc));}
    public void addStudent(int groupId,int studentId)throws SQLException{dao.addStudent(groupId,studentId);}
    public void removeStudent(int groupId,int studentId)throws SQLException{dao.removeStudent(groupId,studentId);}
    public java.util.List<User> students(int groupId,String search)throws SQLException{return dao.studentsInGroup(groupId,search);}
    public String studentGroups(int studentId)throws SQLException{return dao.groupNamesForStudent(studentId);}
    public void assignGroup(int testId,int groupId,int teacherId)throws SQLException{adao.assignToGroup(testId,groupId,teacherId);}
    public void assignStudent(int testId,int studentId,int teacherId)throws SQLException{adao.assignToStudent(testId,studentId,teacherId);}
    public java.util.List<ResultRow> resultRows(Integer groupId,String search)throws SQLException{return rdao.byGroupAndSearch(groupId,search);}
}
