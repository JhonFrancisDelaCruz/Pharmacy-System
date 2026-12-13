package model;

/** A row of the users table. */
public class User {

    private final int id;
    private final String username;
    private final String fullName;
    private final Role role;
    private final boolean active;
    private final boolean mustChangePassword;

    public User(int id, String username, String fullName, Role role, boolean active, boolean mustChangePassword) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public boolean mustChangePassword() { return mustChangePassword; }

    /** Used by the account drop-downs and tables. */
    @Override
    public String toString() {
        return fullName;
    }
}
