package kz.testing.model;

/** Оқу тобы моделі. */
public class Group {
    private int id;
    private String name;
    private String description;
    private int teacherId;

    public Group() {}

    public Group(int id, String name, String description, int teacherId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.teacherId = teacherId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    @Override
    public String toString() {
        return name + (description == null || description.isBlank() ? "" : " - " + description);
    }
}
