package dao;

import db.DBconnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.Session;

/**
 * Records and reads the user activity / audit trail.
 * Table is created automatically on first use if missing.
 */
public class AuditDAO {

    // Performs entry as part of this class's responsibility.
    public record Entry(int id, int userId, String username, String action,
                        String details, Timestamp at) {
    }

    public AuditDAO() {
        ensureTable();
    }

    /** Create audit_log if the database does not have it yet. */
    // Performs ensure table as part of this class's responsibility.
    private void ensureTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS audit_log (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  user_id INT NULL,
                  username VARCHAR(50) NULL,
                  action VARCHAR(100) NOT NULL,
                  details VARCHAR(500) NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  INDEX (created_at),
                  INDEX (user_id)
                )
                """;
        try (Connection c = DBconnection.getConnection();
             Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException ignored) {
            // connection may not be ready at class-load; next call retries
        }
    }

    /** Log an action for the current session user. */
    // Performs log as part of this class's responsibility.
    public void log(String action, String details) {
        log(Session.getUserId(), Session.getUsername(), action, details);
    }

    /** Log an action for a specific user id/name. */
    // Performs log as part of this class's responsibility.
    public void log(int userId, String username, String action, String details) {
        String sql = "INSERT INTO audit_log (user_id, username, action, details) VALUES (?,?,?,?)";
        try (Connection c = DBconnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId > 0) {
                ps.setInt(1, userId);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, username);
            ps.setString(3, action);
            ps.setString(4, details == null ? "" : details);
            ps.executeUpdate();
        } catch (SQLException e) {
            // audit must not break the main flow
            System.err.println("Audit log failed: " + e.getMessage());
        }
    }

    /** Deletes only selected audit records; restricted to Admin users. */
    // Removes the requested by ids while preserving related data rules.
    public int deleteByIds(List<Integer> ids) throws SQLException {
        Session.requireAdmin();
        if (ids == null || ids.isEmpty()) return 0;
        String marks = String.join(",", java.util.Collections.nCopies(ids.size(), "?"));
        String sql = "DELETE FROM audit_log WHERE id IN (" + marks + ")";
        try (Connection c = DBconnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) ps.setInt(i + 1, ids.get(i));
            return ps.executeUpdate();
        }
    }

    /** Newest-first list for the Admin audit screen. */
    // Performs list recent as part of this class's responsibility.
    public List<Entry> listRecent(int limit) throws SQLException {
        Session.requireAdmin();
        String sql = """
                SELECT id, user_id, username, action, details, created_at
                FROM audit_log ORDER BY id DESC LIMIT ?
                """;
        List<Entry> out = new ArrayList<>();
        try (Connection c = DBconnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, Math.min(limit, 2000)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Entry(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("action"),
                            rs.getString("details"),
                            rs.getTimestamp("created_at")));
                }
            }
        }
        return out;
    }
}
