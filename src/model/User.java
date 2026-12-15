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

    // Retrieves id for the current operation.
    public int getId() { return id; }
    // Retrieves username for the current operation.
    public String getUsername() { return username; }
    // Retrieves full name for the current operation.
    public String getFullName() { return fullName; }
    // Retrieves role for the current operation.
    public Role getRole() { return role; }
    // Checks is active and returns whether the condition is satisfied.
    public boolean isActive() { return active; }
    // Performs must change password as part of this class's responsibility.
    public boolean mustChangePassword() { return mustChangePassword; }

    /** Used by the account drop-downs and tables. */
    @Override
    // Performs to string as part of this class's responsibility.
    public String toString() {
        return fullName;
    }
}
