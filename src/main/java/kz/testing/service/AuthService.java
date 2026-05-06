package kz.testing.service;

import kz.testing.dao.UserDao;
import kz.testing.model.Role;
import kz.testing.model.User;
import kz.testing.util.LogUtil;
import kz.testing.util.PasswordUtil;
import kz.testing.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

/** Авторизация және тіркеу бизнес-логикасы. */
public class AuthService {
    private final UserDao userDao = new UserDao();

    public User login(String username, String password) throws SQLException {
        ValidationUtil.requireText(username, "Логин");
        ValidationUtil.requireText(password, "Құпия сөз");
        Optional<User> user = userDao.findByUsername(username.trim());
        if (user.isEmpty() || !user.get().getPasswordHash().equals(PasswordUtil.hash(password))) {
            throw new IllegalArgumentException("Логин немесе құпия сөз қате");
        }
        LogUtil.getLogger().info("Кіру: " + username);
        return user.get();
    }

    /** Студент немесе оқытушы ретінде тіркеу. ADMIN тек админ панельден құрылады. */
    public User registerUser(String username, String password, String fullName, Role role) throws SQLException {
        ValidationUtil.requireText(username, "Логин");
        ValidationUtil.requireText(password, "Құпия сөз");
        ValidationUtil.requireText(fullName, "Аты-жөні");
        if (password.length() < 4) throw new IllegalArgumentException("Құпия сөз кемінде 4 символ болуы керек");
        if (role == null || role == Role.ADMIN) throw new IllegalArgumentException("Тек студент немесе оқытушы ретінде тіркелуге болады");
        if (userDao.findByUsername(username.trim()).isPresent()) throw new IllegalArgumentException("Бұл логин бос емес");
        User user = new User(0, username.trim(), PasswordUtil.hash(password), fullName.trim(), role);
        user.setId(userDao.create(user));
        LogUtil.getLogger().info("Аккаунт тіркелді: " + username + " / " + role.name());
        return user;
    }

    public User registerStudent(String username, String password, String fullName) throws SQLException {
        return registerUser(username, password, fullName, Role.STUDENT);
    }
}
