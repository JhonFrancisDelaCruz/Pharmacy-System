package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;
import util.PasswordHasher;
import util.RecoveryPin;

/** All account, login and recovery SQL. Passwords and PINs are stored only as salted hashes. */
public class UserDAO {

    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final int LOGIN_LOCK_MINUTES = 5;
    public static final int MAX_PIN_ATTEMPTS = 5;
    public static final int PIN_LOCK_MINUTES = 15;

    private static final String COLUMNS = "user_id, username, full_name, role, active, must_change_password";

    // ---------- results ----------

    public enum LoginStatus { OK, WRONG_PASSWORD, LOCKED, INACTIVE, NOT_FOUND }

    public static class LoginResult {
        public final LoginStatus status;
        public final User user;
        public final int attemptsLeft;
        public final int minutesLeft;

        LoginResult(LoginStatus status, User user, int attemptsLeft, int minutesLeft) {
            this.status = status;
            this.user = user;
            this.attemptsLeft = attemptsLeft;
            this.minutesLeft = minutesLeft;
        }
    }

    public enum PinStatus { OK, WRONG_PIN, LOCKED, NO_PIN }

    public static class PinResult {
        public final PinStatus status;
        public final int attemptsLeft;
        public final int minutesLeft;

        PinResult(PinStatus status, int attemptsLeft, int minutesLeft) {
            this.status = status;
            this.attemptsLeft = attemptsLeft;
            this.minutesLeft = minutesLeft;
        }
    }

    // ---------- first-time setup ----------

    public boolean adminExists() throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1");
                ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /**
     * Creates THE Admin account. Fails if one already exists. Besides the check here, the database
     * itself refuses a second Admin (unique key on users.admin_slot).
     */
    public User createAdmin(String fullName, String password, String pin) throws SQLException, AccountException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT 1 FROM users WHERE role = 'ADMIN' FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new AccountException("An Admin account already exists. Setup cannot be run again.");
                    }
                }
                if (nameTaken(con, fullName)) {
                    throw new AccountException("That name is already used by an older account. Add a middle initial or similar.");
                }
                String username = uniqueUsername(con, "admin");
                String sql = "INSERT INTO users (username, password_hash, full_name, role, active, "
                        + "must_change_password, recovery_hash) VALUES (?, ?, ?, 'ADMIN', 1, 0, ?)";
                int id;
                try (PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, username);
                    ps.setString(2, PasswordHasher.hash(password));
                    ps.setString(3, fullName);
                    ps.setString(4, PasswordHasher.hash(RecoveryPin.normalize(pin)));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getInt(1);
                    }
                }
                con.commit();
                return new User(id, username, fullName, Role.ADMIN, true, false);
            } catch (SQLIntegrityConstraintViolationException e) {
                con.rollback();
                throw new AccountException("An Admin account already exists. Setup cannot be run again.");
            } catch (SQLException | AccountException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ---------- login ----------

    /** Active accounts of one role, for the login drop-down. */
    // Performs active users as part of this class's responsibility.
    public List<User> activeUsers(Role role) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE role = ? AND active = 1 ORDER BY full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(read(rs));
                }
            }
        }
        return list;
    }

    /** Returns the single Admin account used by the Recovery PIN flow. */
    // Retrieves admin for the current operation.
    public User findAdmin() throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT " + COLUMNS + " FROM users WHERE role = 'ADMIN' LIMIT 1");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? read(rs) : null;
        }
    }

    // Retrieves by id for the current operation.
    public User findById(int id) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT " + COLUMNS + " FROM users WHERE user_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    /**
     * Simple login by full name (or username). After 5 wrong tries the account is locked
     * for 5 minutes. No role is required.
     */
    public LoginResult loginByName(String nameOrUsername, String password) throws SQLException {
        String key = nameOrUsername == null ? "" : nameOrUsername.trim();
        if (key.isEmpty()) {
            return new LoginResult(LoginStatus.NOT_FOUND, null, 0, 0);
        }
        String sql = "SELECT " + COLUMNS + ", password_hash, failed_logins, "
                + "IFNULL(TIMESTAMPDIFF(SECOND, NOW(), locked_until), 0) AS lock_seconds "
                + "FROM users WHERE full_name = ? OR username = ? LIMIT 1";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new LoginResult(LoginStatus.NOT_FOUND, null, 0, 0);
                }
                User user = read(rs);
                int userId = user.getId();
                String hash = rs.getString("password_hash");
                int failed = rs.getInt("failed_logins");
                long lockSeconds = rs.getLong("lock_seconds");

                if (!user.isActive()) {
                    return new LoginResult(LoginStatus.INACTIVE, null, 0, 0);
                }
                if (lockSeconds > 0) {
                    return new LoginResult(LoginStatus.LOCKED, null, 0, (int) ((lockSeconds + 59) / 60));
                }
                if (PasswordHasher.verify(password, hash)) {
                    if (failed != 0) {
                        run(con, "UPDATE users SET failed_logins = 0, locked_until = NULL WHERE user_id = ?", userId);
                    }
                    return new LoginResult(LoginStatus.OK, user, 0, 0);
                }
                failed++;
                if (failed >= MAX_LOGIN_ATTEMPTS) {
                    try (PreparedStatement lock = con.prepareStatement("UPDATE users SET failed_logins = 0, "
                            + "locked_until = DATE_ADD(NOW(), INTERVAL ? MINUTE) WHERE user_id = ?")) {
                        lock.setInt(1, LOGIN_LOCK_MINUTES);
                        lock.setInt(2, userId);
                        lock.executeUpdate();
                    }
                    return new LoginResult(LoginStatus.LOCKED, null, 0, LOGIN_LOCK_MINUTES);
                }
                try (PreparedStatement count = con.prepareStatement(
                        "UPDATE users SET failed_logins = ? WHERE user_id = ?")) {
                    count.setInt(1, failed);
                    count.setInt(2, userId);
                    count.executeUpdate();
                }
                return new LoginResult(LoginStatus.WRONG_PASSWORD, null, MAX_LOGIN_ATTEMPTS - failed, 0);
            }
        }
    }

    /**
     * Legacy login by user id + role (kept for any old callers). Prefer {@link #loginByName}.
     */
    public LoginResult login(int userId, Role role, String password) throws SQLException {
        String sql = "SELECT " + COLUMNS + ", password_hash, failed_logins, "
                + "IFNULL(TIMESTAMPDIFF(SECOND, NOW(), locked_until), 0) AS lock_seconds "
                + "FROM users WHERE user_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new LoginResult(LoginStatus.NOT_FOUND, null, 0, 0);
                }
                User user = read(rs);
                String hash = rs.getString("password_hash");
                int failed = rs.getInt("failed_logins");
                long lockSeconds = rs.getLong("lock_seconds");

                if (!user.isActive()) {
                    return new LoginResult(LoginStatus.INACTIVE, null, 0, 0);
                }
                if (lockSeconds > 0) {
                    return new LoginResult(LoginStatus.LOCKED, null, 0, (int) ((lockSeconds + 59) / 60));
                }
                if (PasswordHasher.verify(password, hash)) {
                    if (failed != 0) {
                        run(con, "UPDATE users SET failed_logins = 0, locked_until = NULL WHERE user_id = ?", userId);
                    }
                    return new LoginResult(LoginStatus.OK, user, 0, 0);
                }
                failed++;
                if (failed >= MAX_LOGIN_ATTEMPTS) {
                    try (PreparedStatement lock = con.prepareStatement("UPDATE users SET failed_logins = 0, "
                            + "locked_until = DATE_ADD(NOW(), INTERVAL ? MINUTE) WHERE user_id = ?")) {
                        lock.setInt(1, LOGIN_LOCK_MINUTES);
                        lock.setInt(2, userId);
                        lock.executeUpdate();
                    }
                    return new LoginResult(LoginStatus.LOCKED, null, 0, LOGIN_LOCK_MINUTES);
                }
                try (PreparedStatement count = con.prepareStatement(
                        "UPDATE users SET failed_logins = ? WHERE user_id = ?")) {
                    count.setInt(1, failed);
                    count.setInt(2, userId);
                    count.executeUpdate();
                }
                return new LoginResult(LoginStatus.WRONG_PASSWORD, null, MAX_LOGIN_ATTEMPTS - failed, 0);
            }
        }
    }

    /**
     * Saves the new password chosen in the forced-change window and clears the "temporary" flag.
     * The new password may not be the same as the temporary one.
     */
    public void completeForcedChange(int userId, String newPassword) throws SQLException, AccountException {
        try (Connection con = DBconnection.getConnection()) {
            String current;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT password_hash FROM users WHERE user_id = ? AND active = 1 AND must_change_password = 1")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new AccountException("This account no longer needs a password change, or was deactivated.");
                    }
                    current = rs.getString(1);
                }
            }
            if (PasswordHasher.verify(newPassword, current)) {
                throw new AccountException("Choose a password that is different from the temporary one.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET password_hash = ?, must_change_password = 0, failed_logins = 0, "
                    + "locked_until = NULL WHERE user_id = ?")) {
                ps.setString(1, PasswordHasher.hash(newPassword));
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
        }
    }

    // ---------- Admin recovery ----------

    /** Checks the Recovery PIN. After 5 wrong tries the PIN is locked for 15 minutes. */
    // Checks check admin pin and returns whether the condition is satisfied.
    public PinResult checkAdminPin(String pin) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                PinResult result = checkPin(con, pin);
                con.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Sets the Admin's new password and replaces the Recovery PIN, both in one step.
     * The old PIN is checked again here, so nothing changes unless it is still valid.
     * Returns false if the old PIN is no longer valid.
     */
    public boolean resetAdminPassword(String oldPin, String newPassword, String newPin) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (checkPin(con, oldPin).status != PinStatus.OK) {
                    con.commit();   // keep the failed-attempt count
                    return false;
                }
                String sql = "UPDATE users SET password_hash = ?, recovery_hash = ?, must_change_password = 0, "
                        + "failed_logins = 0, locked_until = NULL, pin_failures = 0, pin_locked_until = NULL "
                        + "WHERE role = 'ADMIN'";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, PasswordHasher.hash(newPassword));
                    ps.setString(2, PasswordHasher.hash(RecoveryPin.normalize(newPin)));
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Checks check pin and returns whether the condition is satisfied.
    private PinResult checkPin(Connection con, String pin) throws SQLException {
        String sql = "SELECT user_id, recovery_hash, pin_failures, "
                + "IFNULL(TIMESTAMPDIFF(SECOND, NOW(), pin_locked_until), 0) AS lock_seconds "
                + "FROM users WHERE role = 'ADMIN' FOR UPDATE";
        int id;
        String hash;
        int failed;
        long lockSeconds;
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (!rs.next() || rs.getString("recovery_hash") == null) {
                return new PinResult(PinStatus.NO_PIN, 0, 0);
            }
            id = rs.getInt("user_id");
            hash = rs.getString("recovery_hash");
            failed = rs.getInt("pin_failures");
            lockSeconds = rs.getLong("lock_seconds");
        }
        if (lockSeconds > 0) {
            return new PinResult(PinStatus.LOCKED, 0, (int) ((lockSeconds + 59) / 60));
        }
        if (PasswordHasher.verify(RecoveryPin.normalize(pin), hash)) {
            if (failed != 0) {
                run(con, "UPDATE users SET pin_failures = 0, pin_locked_until = NULL WHERE user_id = ?", id);
            }
            return new PinResult(PinStatus.OK, 0, 0);
        }
        failed++;
        if (failed >= MAX_PIN_ATTEMPTS) {
            try (PreparedStatement ps = con.prepareStatement("UPDATE users SET pin_failures = 0, "
                    + "pin_locked_until = DATE_ADD(NOW(), INTERVAL ? MINUTE) WHERE user_id = ?")) {
                ps.setInt(1, PIN_LOCK_MINUTES);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            return new PinResult(PinStatus.LOCKED, 0, PIN_LOCK_MINUTES);
        }
        try (PreparedStatement ps = con.prepareStatement("UPDATE users SET pin_failures = ? WHERE user_id = ?")) {
            ps.setInt(1, failed);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
        return new PinResult(PinStatus.WRONG_PIN, MAX_PIN_ATTEMPTS - failed, 0);
    }

    // ---------- User Management (Admin screen) ----------

    /** Every Pharmacist and Cashier account, active or not. */
    // Performs staff as part of this class's responsibility.
    public List<User> staff() throws SQLException {
        util.Session.requireAdmin();
        String sql = "SELECT " + COLUMNS + " FROM users WHERE role <> 'ADMIN' ORDER BY active DESC, full_name";
        List<User> list = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(read(rs));
            }
        }
        return list;
    }

    /** Creates a Pharmacist or Cashier with a temporary password, which is returned once. */
    // Performs add staff as part of this class's responsibility.
    public String addStaff(String fullName, Role role) throws SQLException, AccountException {
        util.Session.requireAdmin();
        if (role == null || role == Role.ADMIN) {
            throw new AccountException("Choose a role.");
        }
        try (Connection con = DBconnection.getConnection()) {
            if (nameTaken(con, fullName)) {
                throw new AccountException("An account named \"" + fullName + "\" already exists.");
            }
            String temp = PasswordHasher.temporaryPassword();
            String sql = "INSERT INTO users (username, password_hash, full_name, role, active, must_change_password) "
                    + "VALUES (?, ?, ?, ?, 1, 1)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, uniqueUsername(con, fullName.replaceAll("[^A-Za-z0-9]", "").toLowerCase()));
                ps.setString(2, PasswordHasher.hash(temp));
                ps.setString(3, fullName);
                ps.setString(4, role.name());
                ps.executeUpdate();
            }
            new AuditDAO().log("CREATE_STAFF", "Created account for " + fullName + " with role " + role.name());
            return temp;
        }
    }

    /** Gives a Staff member a new temporary password; they must change it at next login. */
    // Performs reset staff password as part of this class's responsibility.
    public String resetStaffPassword(int userId) throws SQLException, AccountException {
        util.Session.requireAdmin();
        String temp = PasswordHasher.temporaryPassword();
        String sql = "UPDATE users SET password_hash = ?, must_change_password = 1, failed_logins = 0, "
                + "locked_until = NULL WHERE user_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(temp));
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("That account was not found.");
            }
        }
        new AuditDAO().log("RESET_PASSWORD", "Reset password for user ID " + userId);
        return temp;
    }

    /** Permanently deletes a Staff account; Admin accounts are protected. */
    // Removes the requested staff while preserving related data rules.
    public void deleteStaff(int userId) throws SQLException, AccountException {
        util.Session.requireAdmin();
        try (Connection con = DBconnection.getConnection(); PreparedStatement ps = con.prepareStatement(
                "DELETE FROM users WHERE user_id = ? AND role <> 'ADMIN'")) {
            ps.setInt(1, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("Staff account not found or cannot be deleted.");
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new AccountException("This account is linked to existing records and cannot be permanently deleted. Deactivate it instead.");
            }
            throw e;
        }
        new AuditDAO().log("DELETE_STAFF", "Deleted Staff user ID " + userId);
    }

    /** Updates the display name of a Staff account. */
    // Performs rename staff as part of this class's responsibility.
    public void renameStaff(int userId, String fullName) throws SQLException, AccountException {
        util.Session.requireAdmin();
        String name = fullName == null ? "" : fullName.trim();
        if (name.isEmpty()) throw new AccountException("Full name is required.");
        try (Connection con = DBconnection.getConnection();
             PreparedStatement check = con.prepareStatement(
                     "SELECT 1 FROM users WHERE full_name = ? AND user_id <> ? LIMIT 1")) {
            check.setString(1, name);
            check.setInt(2, userId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) throw new AccountException("That full name is already used.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET full_name = ? WHERE user_id = ? AND role <> 'ADMIN'")) {
                ps.setString(1, name);
                ps.setInt(2, userId);
                if (ps.executeUpdate() != 1) throw new AccountException("Staff account not found.");
            }
        }
        new AuditDAO().log("RENAME_STAFF", "Updated name for user ID " + userId);
    }

    // Saves or updates active using the supplied values.
    public void setActive(int userId, boolean active) throws SQLException, AccountException {
        util.Session.requireAdmin();
        update("UPDATE users SET active = ? WHERE user_id = ?", active ? 1 : 0, userId);
        new AuditDAO().log(active ? "ACTIVATE_USER" : "DEACTIVATE_USER", "Changed user ID " + userId);
    }

    // Performs change role as part of this class's responsibility.
    public void changeRole(int userId, Role role) throws SQLException, AccountException {
        util.Session.requireAdmin();
        if (role == null || role == Role.ADMIN) {
            throw new AccountException("Choose a role.");
        }
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE users SET role = ? WHERE user_id = ?")) {
            ps.setString(1, role.name());
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("That account was not found.");
            }
        }
        new AuditDAO().log("CHANGE_ROLE", "Changed role for user ID " + userId + " to " + role.name());
    }

    // ---------- open registration (admin features removed) ----------

    /** Creates any role account from Sign Up. Password is final (no forced change). */
    /**
     * Simple sign-up: full name + username + password.
     * Role is always PHARMACIST (full access). No role is chosen by the user.
     */
    public User signUp(String fullName, String username, String password)
            throws SQLException, AccountException {
        return signUp(fullName, username, Role.STAFF, password);
    }

    /** Sign-up with an explicit role (kept for staff tools). Prefer {@link #signUp(String, String, String)}. */
    // Performs sign up as part of this class's responsibility.
    public User signUp(String fullName, String username, Role role, String password)
            throws SQLException, AccountException {
        util.Session.requireAdmin();
        if (role == Role.ADMIN) throw new AccountException("Admin accounts can only be created during first-time setup.");
        String name = fullName == null ? "" : fullName.trim();
        String user = username == null ? "" : username.trim();
        if (name.isEmpty()) {
            throw new AccountException("Full name is required.");
        }
        if (user.isEmpty()) {
            throw new AccountException("Username is required.");
        }
        if (!user.matches("^[A-Za-z0-9._-]{3,50}$")) {
            throw new AccountException(
                    "Username must be 3-50 characters (letters, numbers, dot, underscore, or hyphen).");
        }
        if (password == null || password.length() < 6) {
            throw new AccountException("Password must be at least 6 characters.");
        }
        Role assigned = role == null ? Role.STAFF : role;
        try (Connection con = DBconnection.getConnection()) {
            if (nameTaken(con, name)) {
                throw new AccountException("An account with full name \"" + name + "\" already exists.");
            }
            if (usernameTaken(con, user)) {
                throw new AccountException("Username \"" + user + "\" is already taken.");
            }
            String sql = "INSERT INTO users (username, password_hash, full_name, role, active, must_change_password) "
                    + "VALUES (?, ?, ?, ?, 1, 0)";
            int id;
            try (PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user);
                ps.setString(2, PasswordHasher.hash(password));
                ps.setString(3, name);
                ps.setString(4, assigned.name());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
            }
            return new User(id, user, name, assigned, true, false);
        }
    }

    /** Legacy overload (auto-generates username from full name). Prefer the version with username. */
    // Performs sign up as part of this class's responsibility.
    public User signUp(String fullName, Role role, String password) throws SQLException, AccountException {
        String name = fullName == null ? "" : fullName.trim();
        String base = name.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
        if (base.isEmpty()) {
            base = "user";
        }
        try (Connection con = DBconnection.getConnection()) {
            return signUp(name, uniqueUsername(con, base), role, password);
        }
    }

    /** Direct password reset from Forgot Password (no Recovery PIN). */
    // Performs reset password direct as part of this class's responsibility.
    public void resetPasswordDirect(int userId, String newPassword) throws SQLException, AccountException {
        if (newPassword == null || newPassword.length() < 6) {
            throw new AccountException("Password must be at least 6 characters.");
        }
        String sql = "UPDATE users SET password_hash = ?, must_change_password = 0, failed_logins = 0, "
                + "locked_until = NULL WHERE user_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(newPassword));
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("Account not found.");
            }
        }
    }

    /** Reset password by full name (simple forgot-password flow). */
    // Performs reset password by name as part of this class's responsibility.
    public void resetPasswordByName(String fullName, String newPassword) throws SQLException, AccountException {
        String name = fullName == null ? "" : fullName.trim();
        if (name.isEmpty()) {
            throw new AccountException("Full name is required.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new AccountException("Password must be at least 6 characters.");
        }
        String sql = "UPDATE users SET password_hash = ?, must_change_password = 0, failed_logins = 0, "
                + "locked_until = NULL WHERE full_name = ? OR username = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(newPassword));
            ps.setString(2, name);
            ps.setString(3, name);
            if (ps.executeUpdate() < 1) {
                throw new AccountException("No account found with that name.");
            }
        }
    }

    // ---------- profile (any logged-in user) ----------

    /** Updates the display name of the signed-in account. */
    // Updates full name so the latest state is displayed.
    public void updateFullName(int userId, String fullName) throws SQLException, AccountException {
        String name = fullName == null ? "" : fullName.trim();
        if (name.isEmpty()) {
            throw new AccountException("Full name is required.");
        }
        try (Connection con = DBconnection.getConnection()) {
            if (nameTakenExcept(con, name, userId)) {
                throw new AccountException("An account named \"" + name + "\" already exists.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET full_name = ? WHERE user_id = ?")) {
                ps.setString(1, name);
                ps.setInt(2, userId);
                if (ps.executeUpdate() != 1) {
                    throw new AccountException("Account not found.");
                }
            }
        }
    }

    /**
     * Changes the password of the signed-in user after verifying the current one.
     * New password must differ from the old.
     */
    public void changeOwnPassword(int userId, String currentPassword, String newPassword)
            throws SQLException, AccountException {
        if (newPassword == null || newPassword.length() < 6) {
            throw new AccountException("New password must be at least 6 characters.");
        }
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT password_hash FROM users WHERE user_id = ? AND active = 1")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AccountException("Account not found or inactive.");
                }
                String hash = rs.getString("password_hash");
                if (!PasswordHasher.verify(currentPassword, hash)) {
                    throw new AccountException("Current password is incorrect.");
                }
                if (PasswordHasher.verify(newPassword, hash)) {
                    throw new AccountException("New password must be different from the current one.");
                }
            }
        }
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE users SET password_hash = ?, must_change_password = 0, failed_logins = 0, "
                                + "locked_until = NULL WHERE user_id = ?")) {
            ps.setString(1, PasswordHasher.hash(newPassword));
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("Account not found.");
            }
        }
    }

    /**
     * Creates staff with an optional custom temporary password. If tempPassword is null/blank,
     * a random one is generated (same as addStaff without a password).
     */
    public String addStaff(String fullName, Role role, String tempPassword)
            throws SQLException, AccountException {
        if (role == null) {
            throw new AccountException("Choose a role.");
        }
        String temp = (tempPassword == null || tempPassword.isBlank())
                ? PasswordHasher.temporaryPassword() : tempPassword.trim();
        if (temp.length() < 6) {
            throw new AccountException("Temporary password must be at least 6 characters.");
        }
        try (Connection con = DBconnection.getConnection()) {
            if (nameTaken(con, fullName)) {
                throw new AccountException("An account named \"" + fullName + "\" already exists.");
            }
            String sql = "INSERT INTO users (username, password_hash, full_name, role, active, must_change_password) "
                    + "VALUES (?, ?, ?, ?, 1, 1)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, uniqueUsername(con, fullName.replaceAll("[^A-Za-z0-9]", "").toLowerCase()));
                ps.setString(2, PasswordHasher.hash(temp));
                ps.setString(3, fullName);
                ps.setString(4, role.name());
                ps.executeUpdate();
            }
            return temp;
        }
    }

    /**
     * Resets a staff password to a chosen temporary value (or generates one if blank).
     * Sets must_change_password so status becomes "Pending Password Reset".
     */
    public String resetStaffPassword(int userId, String tempPassword)
            throws SQLException, AccountException {
        String temp = (tempPassword == null || tempPassword.isBlank())
                ? PasswordHasher.temporaryPassword() : tempPassword.trim();
        if (temp.length() < 6) {
            throw new AccountException("Temporary password must be at least 6 characters.");
        }
        String sql = "UPDATE users SET password_hash = ?, must_change_password = 1, failed_logins = 0, "
                + "locked_until = NULL WHERE user_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(temp));
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("That account was not found.");
            }
        }
        return temp;
    }

    // Performs name taken except as part of this class's responsibility.
    private static boolean nameTakenExcept(Connection con, String fullName, int exceptId)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM users WHERE LOWER(full_name) = LOWER(?) AND user_id <> ?")) {
            ps.setString(1, fullName);
            ps.setInt(2, exceptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ---------- helpers ----------

    private void update(String sql, int value, int userId) throws SQLException, AccountException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, value);
            ps.setInt(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new AccountException("That account was not found.");
            }
        }
    }

    // Performs run as part of this class's responsibility.
    private static void run(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Performs name taken as part of this class's responsibility.
    private static boolean nameTaken(Connection con, String fullName) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM users WHERE LOWER(full_name) = LOWER(?)")) {
            ps.setString(1, fullName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Performs username taken as part of this class's responsibility.
    private static boolean usernameTaken(Connection con, String username) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?)")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Internal login name (never typed by users). Adds a number if the name is taken. */
    // Performs unique username as part of this class's responsibility.
    private static String uniqueUsername(Connection con, String base) throws SQLException {
        String stem = base.isEmpty() ? "user" : base.substring(0, Math.min(base.length(), 40));
        String candidate = stem;
        for (int n = 2; ; n++) {
            try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM users WHERE username = ?")) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
            }
            candidate = stem + n;
        }
    }

    // Retrieves  for the current operation.
    private static User read(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("full_name"),
                Role.fromDb(rs.getString("role")), rs.getInt("active") == 1, rs.getInt("must_change_password") == 1);
    }
}
