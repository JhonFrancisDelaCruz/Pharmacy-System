package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Safe one-time migration from the older Pharmacist/Cashier role column. */
public final class DatabaseMigrator {
    private DatabaseMigrator() {}

    // Performs migrate roles as part of this class's responsibility.
    public static void migrateRoles() throws SQLException {
        try (Connection c = DBconnection.getConnection(); Statement s = c.createStatement()) {
            if (!roleIsVarchar(c)) {
                // Drop the dependent generated column before widening an older ENUM role column.
                if (columnExists(c, "admin_slot")) {
                    if (indexExists(c, "uq_single_admin")) s.execute("ALTER TABLE users DROP INDEX uq_single_admin");
                    s.execute("ALTER TABLE users DROP COLUMN admin_slot");
                }
                s.execute("ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STAFF'");
            }
            if (!columnExists(c, "admin_slot")) {
                s.execute("ALTER TABLE users ADD COLUMN admin_slot TINYINT "
                        + "GENERATED ALWAYS AS (CASE WHEN role = 'ADMIN' THEN 1 ELSE NULL END) STORED");
            }
            if (!indexExists(c, "uq_single_admin")) {
                s.execute("ALTER TABLE users ADD UNIQUE KEY uq_single_admin (admin_slot)");
            }
            // The previous version stored the first-time owner account as PHARMACIST.
            try (PreparedStatement p = c.prepareStatement(
                    "UPDATE users SET role='ADMIN' WHERE role='PHARMACIST' "
                    + "AND NOT EXISTS (SELECT 1 FROM users WHERE role='ADMIN') AND user_id=(SELECT owner_id FROM (SELECT MIN(user_id) owner_id "
                    + "FROM users WHERE role='PHARMACIST') x)")) {
                p.executeUpdate();
            }
            s.executeUpdate("UPDATE users SET role='STAFF' WHERE role IN ('PHARMACIST','CASHIER')");
        }
    }

    // Performs role is varchar as part of this class's responsibility.
    private static boolean roleIsVarchar(Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "SELECT DATA_TYPE FROM information_schema.columns WHERE table_schema=DATABASE() "
                + "AND table_name='users' AND column_name='role'");
             ResultSet r = p.executeQuery()) {
            return r.next() && "varchar".equalsIgnoreCase(r.getString(1));
        }
    }

    // Performs column exists as part of this class's responsibility.
    private static boolean columnExists(Connection c, String name) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() "
                + "AND table_name='users' AND column_name=?")) {
            p.setString(1, name);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    // Performs index exists as part of this class's responsibility.
    private static boolean indexExists(Connection c, String name) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "SELECT 1 FROM information_schema.statistics WHERE table_schema=DATABASE() "
                + "AND table_name='users' AND index_name=?")) {
            p.setString(1, name);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }
}
