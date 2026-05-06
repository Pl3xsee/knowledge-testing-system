package kz.testing.service;
import kz.testing.dao.UserDao; import kz.testing.model.*; import kz.testing.util.*; import java.sql.*;
public class AuthService {
    private final UserDao userDao=new UserDao();
    public User login(String username,String password)throws SQLException{
        ValidationUtil.requireText(username,"Логин"); ValidationUtil.requireText(password,"Құпия сөз");
        User u=userDao.findByUsername(username.trim()).orElseThrow(()->new IllegalArgumentException("Логин немесе құпия сөз қате"));
        if(!u.getPasswordHash().equals(PasswordUtil.hash(password))) throw new IllegalArgumentException("Логин немесе құпия сөз қате");
        LogUtil.getLogger().info("Login: "+username); return u;
    }
    public void register(String username,String password,String fullName,Role role)throws SQLException{
        ValidationUtil.requireText(username,"Логин"); ValidationUtil.requireText(password,"Құпия сөз"); ValidationUtil.requireText(fullName,"Аты-жөні");
        if(password.length()<4) throw new IllegalArgumentException("Құпия сөз кемінде 4 символ болуы керек");
        if(role==Role.ADMIN) throw new IllegalArgumentException("Әкімші тек Admin панелі арқылы құрылады");
        if(userDao.findByUsername(username.trim()).isPresent()) throw new IllegalArgumentException("Бұл логин бос емес");
        User u=new User(0,username.trim(),PasswordUtil.hash(password),fullName.trim(),role); userDao.create(u);
    }
}
