package kz.testing.model;

/** Жүйедегі пайдаланушы рөлдері. */
public enum Role {
    STUDENT("Студент"),
    TEACHER("Оқытушы"),
    ADMIN("Әкімші");

    private final String displayName;

    Role(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}
