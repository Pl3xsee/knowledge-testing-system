package kz.testing.model;

/** Пайдаланушы моделі. */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private Role role;
    private String photoPath = "";
    private String notes = "";

    public User() {}

    public User(int id, String username, String passwordHash, String fullName, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getPhotoPath() { return photoPath == null ? "" : photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public String getNotes() { return notes == null ? "" : notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() { return fullName + " (" + username + ", " + role.getDisplayName() + ")"; }
}
