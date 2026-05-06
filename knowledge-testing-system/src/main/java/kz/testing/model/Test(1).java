package kz.testing.model;
public class Test {
    private int id; private String title; private String description; private int timeLimitMinutes; private int teacherId;
    private String teacherName; private int questionCount; private String createdAt;
    public Test(){}
    public Test(int id, String title, String description, int timeLimitMinutes, int teacherId){
        this.id=id; this.title=title; this.description=description; this.timeLimitMinutes=timeLimitMinutes; this.teacherId=teacherId;
    }
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public int getTimeLimitMinutes(){return timeLimitMinutes;} public void setTimeLimitMinutes(int timeLimitMinutes){this.timeLimitMinutes=timeLimitMinutes;}
    public int getTeacherId(){return teacherId;} public void setTeacherId(int teacherId){this.teacherId=teacherId;}
    public String getTeacherName(){return teacherName;} public void setTeacherName(String teacherName){this.teacherName=teacherName;}
    public int getQuestionCount(){return questionCount;} public void setQuestionCount(int questionCount){this.questionCount=questionCount;}
    public String getCreatedAt(){return createdAt;} public void setCreatedAt(String createdAt){this.createdAt=createdAt;}
    public String toString(){return title;}
}
