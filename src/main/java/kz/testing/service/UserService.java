package kz.testing.service;

import kz.testing.dao.UserDao;
import kz.testing.model.Role;
import kz.testing.model.User;
import kz.testing.util.LogUtil;
import kz.testing.util.PasswordUtil;
import kz.testing.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/** Әкімшіге арналған пайдаланушыларды басқару қызметі. */
public class UserService {
    private final UserDao userDao = new UserDao();

    public List<User> allUsers() throws SQLException { return userDao.findAll(); }

    public User findById(int id) throws SQLException {
        return userDao.findById(id).orElseThrow(() -> new IllegalArgumentException("Пайдаланушы табылмады"));
    }

    public void createUser(String username, String password, String fullName, Role role) throws SQLException {
        ValidationUtil.requireText(username, "Логин");
        ValidationUtil.requireText(password, "Құпия сөз");
        ValidationUtil.requireText(fullName, "Аты-жөні");
        if (userDao.findByUsername(username.trim()).isPresent()) throw new IllegalArgumentException("Логин бос емес");
        userDao.create(new User(0, username.trim(), PasswordUtil.hash(password), fullName.trim(), role));
        LogUtil.getLogger().info("Пайдаланушы құрылды: " + username);
    }

    public void updateUser(int id, String username, String fullName, Role role) throws SQLException {
        ValidationUtil.requireText(username, "Логин");
        ValidationUtil.requireText(fullName, "Аты-жөні");
        userDao.update(new User(id, username.trim(), "", fullName.trim(), role));
        LogUtil.getLogger().info("Пайдаланушы өзгертілді: id=" + id);
    }

    public void updateProfile(int id, String fullName, String photoPath, String notes) throws SQLException {
        ValidationUtil.requireText(fullName, "Аты-жөні");
        userDao.updateProfile(id, fullName.trim(), photoPath, notes);
        LogUtil.getLogger().info("Профиль жаңартылды: id=" + id);
    }

    public void changePassword(int id, String password) throws SQLException {
        ValidationUtil.requireText(password, "Жаңа құпия сөз");
        userDao.updatePassword(id, PasswordUtil.hash(password));
    }

    public void deleteUser(int id) throws SQLException {
        userDao.delete(id);
        LogUtil.getLogger().info("Пайдаланушы өшірілді: id=" + id);
    }
}
