package kz.testing.service;

import kz.testing.dao.AssignmentDao;
import kz.testing.dao.QuestionDao;
import kz.testing.dao.ResultDao;
import kz.testing.dao.TestDao;
import kz.testing.model.Question;
import kz.testing.model.Result;
import kz.testing.model.Test;
import kz.testing.util.LogUtil;
import kz.testing.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/** Тест, сұрақ және нәтиже бизнес-логикасы. */
public class TestService {
    private final TestDao testDao = new TestDao();
    private final QuestionDao questionDao = new QuestionDao();
    private final ResultDao resultDao = new ResultDao();
    private final AssignmentDao assignmentDao = new AssignmentDao();

    public int createTest(String title, String description, int minutes, int teacherId) throws SQLException {
        ValidationUtil.requireText(title, "Тест атауы");
        ValidationUtil.requirePositive(minutes, "Уақыт лимиті");
        int id = testDao.create(new Test(0, title.trim(), description == null ? "" : description.trim(), minutes, teacherId));
        LogUtil.getLogger().info("Тест құрылды: " + title);
        return id;
    }

    public void updateTest(int testId, String title, String description, int minutes) throws SQLException {
        ValidationUtil.requireText(title, "Тест атауы");
        ValidationUtil.requirePositive(minutes, "Уақыт лимиті");
        Test test = testDao.findById(testId).orElseThrow(() -> new IllegalArgumentException("Тест табылмады"));
        test.setTitle(title.trim());
        test.setDescription(description == null ? "" : description.trim());
        test.setTimeLimitMinutes(minutes);
        testDao.update(test);
        LogUtil.getLogger().info("Тест өзгертілді: " + testId);
    }

    public void addQuestion(int testId, String text, String[] options, int correct) throws SQLException {
        validateQuestion(text, options, correct);
        questionDao.create(new Question(0, testId, text.trim(), options[0].trim(), options[1].trim(), options[2].trim(), options[3].trim(), correct));
        LogUtil.getLogger().info("Сұрақ қосылды: testId=" + testId);
    }

    public void updateQuestion(int questionId, String text, String[] options, int correct) throws SQLException {
        validateQuestion(text, options, correct);
        Question q = questionDao.findById(questionId).orElseThrow(() -> new IllegalArgumentException("Сұрақ табылмады"));
        q.setText(text.trim());
        q.setOptions(new String[]{options[0].trim(), options[1].trim(), options[2].trim(), options[3].trim()});
        q.setCorrectOption(correct);
        questionDao.update(q);
        LogUtil.getLogger().info("Сұрақ өзгертілді: questionId=" + questionId);
    }

    private void validateQuestion(String text, String[] options, int correct) {
        ValidationUtil.requireText(text, "Сұрақ мәтіні");
        if (options == null || options.length != 4) throw new IllegalArgumentException("4 жауап нұсқасы керек");
        for (int i = 0; i < 4; i++) ValidationUtil.requireText(options[i], "Жауап " + (i + 1));
        if (correct < 0 || correct > 3) throw new IllegalArgumentException("Дұрыс жауап A-D аралығында болуы керек");
    }

    public List<Test> allTests() throws SQLException { return testDao.findAll(); }
    public List<Test> availableTestsForStudent(int studentId) throws SQLException { return testDao.findAvailableForStudent(studentId); }
    public List<Test> testsByTeacher(int teacherId) throws SQLException { return testDao.findByTeacher(teacherId); }
    public List<Question> questions(int testId) throws SQLException { return questionDao.findByTest(testId); }
    public List<Result> allResults() throws SQLException { return resultDao.findAll(); }
    public List<Result> studentResults(int userId) throws SQLException { return resultDao.findByStudent(userId); }

    public Result saveResult(int userId, int testId, int score, int total) throws SQLException {
        Result result = new Result();
        result.setUserId(userId);
        result.setTestId(testId);
        result.setScore(score);
        result.setTotal(total);
        result.setPercentage(total == 0 ? 0 : (score * 100.0 / total));
        result.setId(resultDao.create(result));
        LogUtil.getLogger().info("Нәтиже сақталды: userId=" + userId + ", testId=" + testId);
        return result;
    }

    public void deleteTest(int testId) throws SQLException {
        testDao.delete(testId);
        LogUtil.getLogger().info("Тест өшірілді: id=" + testId);
    }

    public void deleteQuestion(int questionId) throws SQLException {
        questionDao.delete(questionId);
        LogUtil.getLogger().info("Сұрақ өшірілді: id=" + questionId);
    }

    public void assignTestToGroup(int testId, int groupId, int teacherId) throws SQLException {
        assignmentDao.assignToGroup(testId, groupId, teacherId);
        LogUtil.getLogger().info("Тест топқа тағайындалды: testId=" + testId + ", groupId=" + groupId);
    }

    public void assignTestToStudent(int testId, int studentId, int teacherId) throws SQLException {
        assignmentDao.assignToStudent(testId, studentId, teacherId);
        LogUtil.getLogger().info("Тест студентке тағайындалды: testId=" + testId + ", studentId=" + studentId);
    }

    public void clearAssignments(int testId) throws SQLException {
        assignmentDao.clearAssignments(testId);
    }
}
