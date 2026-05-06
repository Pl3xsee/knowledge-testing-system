package kz.testing.model;
public class Question {
    private int id; private int testId; private String questionText; private final String[] options = new String[4]; private int correctOption;
    public Question(){}
    public Question(int id, int testId, String questionText, String a, String b, String c, String d, int correctOption){
        this.id=id; this.testId=testId; this.questionText=questionText; options[0]=a; options[1]=b; options[2]=c; options[3]=d; this.correctOption=correctOption;
    }
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public int getTestId(){return testId;} public void setTestId(int testId){this.testId=testId;}
    public String getQuestionText(){return questionText;} public void setQuestionText(String questionText){this.questionText=questionText;}
    public String[] getOptions(){return options;} public void setOption(int i, String v){options[i]=v;}
    public int getCorrectOption(){return correctOption;} public void setCorrectOption(int correctOption){this.correctOption=correctOption;}
}
