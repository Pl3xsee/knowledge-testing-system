package kz.testing.model;

/** Сұрақ моделі: 4 жауап нұсқасы және дұрыс жауап индексі. */
public class Question {
    private int id;
    private int testId;
    private String text;
    private String[] options = new String[4];
    private int correctOption;

    public Question() {}

    public Question(int id, int testId, String text, String optionA, String optionB, String optionC, String optionD, int correctOption) {
        this.id = id;
        this.testId = testId;
        this.text = text;
        this.options[0] = optionA;
        this.options[1] = optionB;
        this.options[2] = optionC;
        this.options[3] = optionD;
        this.correctOption = correctOption;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String[] getOptions() { return options; }
    public void setOptions(String[] options) { this.options = options; }
    public int getCorrectOption() { return correctOption; }
    public void setCorrectOption(int correctOption) { this.correctOption = correctOption; }
}
