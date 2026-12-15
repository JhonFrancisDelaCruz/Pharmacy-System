package util;

import model.Role;
import model.User;

/**
 * Holds the currently logged-in user for the whole application.
 * Call {@link #start(User)} after a successful login and {@link #clear()} on logout.
 */
public final class Session {

    private static User current;

    private Session() {
    }

    /** Start a session for the given authenticated user. */
    public static void start(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user required");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("Cannot start session for deactivated account");
        }
        current = user;
    }

    /** End the session (logout). */
    public static void clear() {
        current = null;
    }

    public static boolean isLoggedIn() {
        return current != null;
    }

    public static User getUser() {
        return current;
    }

    public static int getUserId() {
        return current == null ? 0 : current.getId();
    }

    public static String getUserName() {
        return current == null ? "" : current.getFullName();
    }

    public static String getUsername() {
        return current == null ? "" : current.getUsername();
    }

    public static Role getRole() {
        return current == null ? Role.STAFF : current.getRole();
    }

    public static boolean isAdmin() {
        return current != null && current.getRole().isAdmin();
    }

    /** Throw if the current user is not an admin (for sensitive operations). */
    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new SecurityException("Admin role required");
        }
    }
}
