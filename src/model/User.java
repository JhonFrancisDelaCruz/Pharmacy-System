package model;

/** A row of the users table. */
public class User {

    private final int id;
    private final String username;
    private final String fullName;
    private final Role role;
    private final boolean active;
    private final boolean mustChangePassword;

    // Creates user with the supplied values and prepares its required state.
    public User(int id, String username, String fullName, Role role, boolean active, boolean mustChangePassword) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
    }

    // Returns the current id value.
    public int getId() { return id; }

    // Returns the current username value.
    public String getUsername() { return username; }

    // Returns the current full name value.
    public String getFullName() { return fullName; }

    // Returns the current role value.
    public Role getRole() { return role; }

    // Returns whether is active is true.
    public boolean isActive() { return active; }

    // Handles the must change password operation for this class.
    public boolean mustChangePassword() { return mustChangePassword; }

    /** Used by the account drop-downs and tables. */
    @Override

    public String toString() {
        return fullName;
    }
}
