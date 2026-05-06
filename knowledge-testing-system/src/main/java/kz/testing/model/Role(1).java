package kz.testing.model;
public enum Role {
    STUDENT("Студент"), TEACHER("Оқытушы"), ADMIN("Әкімші");
    private final String displayName;
    Role(String displayName){ this.displayName = displayName; }
    public String getDisplayName(){ return displayName; }
    public String toString(){ return displayName; }
}
