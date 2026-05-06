package kz.testing.model;

/** Тест моделі. */
public class Test {
    private int id;
    private String title;
    private String description;
    private int timeLimitMinutes;
    private int teacherId;

    public Test() {}

    public Test(int id, String title, String description, int timeLimitMinutes, int teacherId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.timeLimitMinutes = timeLimitMinutes;
        this.teacherId = teacherId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public void setTimeLimitMinutes(int timeLimitMinutes) { this.timeLimitMinutes = timeLimitMinutes; }
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    @Override
    public String toString() { return title + " (" + timeLimitMinutes + " мин)"; }
}
