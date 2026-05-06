package kz.testing.service;

import kz.testing.dao.GroupDao;
import kz.testing.dao.UserDao;
import kz.testing.model.Group;
import kz.testing.model.Role;
import kz.testing.model.User;
import kz.testing.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/** Топтар және студенттерді топтарға бөлу бизнес-логикасы. */
public class GroupService {
    private final GroupDao groupDao = new GroupDao();
    private final UserDao userDao = new UserDao();

    public List<Group> groupsByTeacher(int teacherId) throws SQLException {
        return groupDao.findByTeacher(teacherId);
    }

    public List<User> allStudents() throws SQLException {
        return userDao.findByRole(Role.STUDENT);
    }

    public List<User> studentsInGroup(int groupId) throws SQLException {
        return groupDao.findStudentsInGroup(groupId);
    }

    public int createGroup(String name, String description, int teacherId) throws SQLException {
        ValidationUtil.requireText(name, "Топ атауы");
        return groupDao.create(new Group(0, name.trim(), description == null ? "" : description.trim(), teacherId));
    }

    public void updateGroup(int id, String name, String description, int teacherId) throws SQLException {
        ValidationUtil.requireText(name, "Топ атауы");
        groupDao.update(new Group(id, name.trim(), description == null ? "" : description.trim(), teacherId));
    }

    public void deleteGroup(int groupId) throws SQLException {
        groupDao.delete(groupId);
    }

    public void addStudentToGroup(int groupId, int studentId) throws SQLException {
        groupDao.addStudent(groupId, studentId);
    }

    public void removeStudentFromGroup(int groupId, int studentId) throws SQLException {
        groupDao.removeStudent(groupId, studentId);
    }
}
