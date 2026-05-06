package kz.testing.service;
import kz.testing.dao.UserDao; import kz.testing.model.*; import kz.testing.util.*; import java.sql.*; import java.util.*;
public class UserService {
    private final UserDao dao=new UserDao();
    public java.util.List<User> all()throws SQLException{return dao.findAll();}
    public java.util.List<User> students()throws SQLException{return dao.findStudents();}
    public java.util.List<User> studentsNotInGroup(int groupId)throws SQLException{return dao.findStudentsNotInGroup(groupId);}
    public void create(String username,String password,String fullName,Role role)throws SQLException{ValidationUtil.requireText(username,"Логин");ValidationUtil.requireText(password,"Құпия сөз");ValidationUtil.requireText(fullName,"Аты-жөні"); if(dao.findByUsername(username.trim()).isPresent())throw new IllegalArgumentException("Логин бос емес"); User u=new User(0,username.trim(),PasswordUtil.hash(password),fullName.trim(),role); dao.create(u);}
    public void update(User u,String newPassword)throws SQLException{ValidationUtil.requireText(u.getUsername(),"Логин");ValidationUtil.requireText(u.getFullName(),"Аты-жөні"); dao.update(u); if(!ValidationUtil.isBlank(newPassword)) dao.updatePassword(u.getId(),PasswordUtil.hash(newPassword));}
    public void delete(int id,int current)throws SQLException{if(id==current)throw new IllegalArgumentException("Өзіңізді өшіруге болмайды"); dao.delete(id);}
    public void saveProfile(User u)throws SQLException{dao.update(u);}
}
