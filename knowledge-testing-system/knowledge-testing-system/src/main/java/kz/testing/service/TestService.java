package kz.testing.service;
import kz.testing.dao.*; import kz.testing.model.*; import kz.testing.util.*; import java.sql.*; import java.util.*;
public class TestService {
    private final TestDao testDao=new TestDao(); private final QuestionDao qDao=new QuestionDao(); private final ResultDao rDao=new ResultDao();
    public java.util.List<Test> byTeacher(int teacherId)throws SQLException{return testDao.findByTeacher(teacherId);}
    public java.util.List<Test> all()throws SQLException{return testDao.findAll();}
    public java.util.List<Test> available(int studentId)throws SQLException{return testDao.findAvailableForStudent(studentId);}
    public int create(String title,String desc,int minutes,int teacherId)throws SQLException{ValidationUtil.requireText(title,"Тест атауы");ValidationUtil.requirePositive(minutes,"Уақыт");Test t=new Test(0,title.trim(),desc,minutes,teacherId);return testDao.create(t);}
    public void update(int id,String title,String desc,int minutes)throws SQLException{ValidationUtil.requireText(title,"Тест атауы");ValidationUtil.requirePositive(minutes,"Уақыт");Test t=testDao.findById(id).orElseThrow(()->new IllegalArgumentException("Тест табылмады"));t.setTitle(title.trim());t.setDescription(desc);t.setTimeLimitMinutes(minutes);testDao.update(t);}
    public void delete(int id)throws SQLException{testDao.delete(id);}
    public java.util.List<Question> questions(int testId)throws SQLException{return qDao.findByTest(testId);}
    public void addQuestion(int testId,String text,String[] opts,int corr)throws SQLException{validateQ(text,opts,corr);Question q=new Question();q.setTestId(testId);q.setQuestionText(text.trim());for(int i=0;i<4;i++)q.setOption(i,opts[i].trim());q.setCorrectOption(corr);qDao.create(q);}
    public void updateQuestion(Question q)throws SQLException{validateQ(q.getQuestionText(),q.getOptions(),q.getCorrectOption());qDao.update(q);}
    public void deleteQuestion(int id)throws SQLException{qDao.delete(id);}
    public void saveResult(int userId,int testId,int score,int total)throws SQLException{rDao.create(userId,testId,score,total);}
    public java.util.List<ResultRow> myResults(int userId)throws SQLException{return rDao.byStudent(userId);}
    private void validateQ(String text,String[] opts,int corr){ValidationUtil.requireText(text,"Сұрақ"); if(opts==null||opts.length!=4)throw new IllegalArgumentException("4 жауап керек"); for(String o:opts)ValidationUtil.requireText(o,"Жауап"); if(corr<0||corr>3)throw new IllegalArgumentException("Дұрыс жауап қате");}
}
