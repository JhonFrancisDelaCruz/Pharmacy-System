package util;

import db.DBconnection;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin-only MySQL backup / restore helpers.
 * Backup writes a portable .sql text dump (structure + data).
 * Restore executes statements from a previously saved .sql file.
 */
public final class DbBackup {

    private DbBackup() {
    }

    /** Suggested file name: pharmastock_YYYYMMDD_HHMMSS.sql */
    // Performs default file name as part of this class's responsibility.
    public static String defaultFileName() {
        return "pharmastock_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                + ".sql";
    }

    /**
     * Export every table in the connected database to {@code target}.
     * Returns number of tables dumped.
     */
    public static int exportTo(Path target) throws SQLException, IOException {
        Session.requireAdmin();
        List<String> tables = new ArrayList<>();
        try (Connection c = DBconnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES")) {
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("-- PharmaStock backup ").append(LocalDateTime.now()).append('\n');
        sb.append("SET FOREIGN_KEY_CHECKS=0;\n\n");

        try (Connection c = DBconnection.getConnection()) {
            for (String table : tables) {
                dumpTable(c, table, sb);
            }
        }
        sb.append("SET FOREIGN_KEY_CHECKS=1;\n");

        Files.writeString(target, sb.toString(), StandardCharsets.UTF_8);
        new dao.AuditDAO().log("BACKUP", "Exported " + tables.size() + " tables to " + target.getFileName());
        return tables.size();
    }

    // Performs dump table as part of this class's responsibility.
    private static void dumpTable(Connection c, String table, StringBuilder sb) throws SQLException {
        // structure
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SHOW CREATE TABLE `" + table + "`")) {
            if (rs.next()) {
                sb.append("DROP TABLE IF EXISTS `").append(table).append("`;\n");
                sb.append(rs.getString(2)).append(";\n\n");
            }
        }
        // data
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM `" + table + "`")) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            while (rs.next()) {
                sb.append("INSERT INTO `").append(table).append("` VALUES (");
                for (int i = 1; i <= cols; i++) {
                    if (i > 1) {
                        sb.append(',');
                    }
                    Object v = rs.getObject(i);
                    if (v == null) {
                        sb.append("NULL");
                    } else if (v instanceof Number || v instanceof Boolean) {
                        sb.append(v);
                    } else {
                        sb.append('\'').append(escape(String.valueOf(v))).append('\'');
                    }
                }
                sb.append(");\n");
            }
            sb.append('\n');
        }
    }

    /** Split only on semicolons outside quoted SQL strings and identifiers. */
    // Performs split statements as part of this class's responsibility.
    private static List<String> splitStatements(String sql) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        char quote = 0;
        for (int i = 0; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            current.append(ch);
            if (quote != 0) {
                if (ch == '\\' && i + 1 < sql.length()) {
                    current.append(sql.charAt(++i));
                } else if (ch == quote) {
                    if (i + 1 < sql.length() && sql.charAt(i + 1) == quote) {
                        current.append(sql.charAt(++i));
                    } else {
                        quote = 0;
                    }
                }
            } else if (ch == '\'' || ch == '"' || ch == '`') {
                quote = ch;
            } else if (ch == ';') {
                parts.add(current.substring(0, current.length() - 1));
                current.setLength(0);
            }
        }
        if (!current.toString().isBlank()) parts.add(current.toString());
        return parts;
    }

    // Performs escape as part of this class's responsibility.
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("'", "''").replace("\n", "\\n").replace("\r", "\\r");
    }

    /**
     * Run a .sql dump against the current database.
     * Splits on semicolon; skips empty / comment-only chunks.
     */
    public static int restoreFrom(Path source) throws SQLException, IOException {
        Session.requireAdmin();
        String sql = Files.readString(source, StandardCharsets.UTF_8);
        int ran = 0;
        try (Connection c = DBconnection.getConnection();
             Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS=0");
            for (String part : splitStatements(sql)) {
                String stmt = part.trim();
                if (stmt.isEmpty()) {
                    continue;
                }
                // drop leading comment lines inside the chunk
                StringBuilder clean = new StringBuilder();
                for (String line : stmt.split("\n")) {
                    String t = line.trim();
                    if (!t.startsWith("--")) {
                        clean.append(line).append('\n');
                    }
                }
                String finalSql = clean.toString().trim();
                if (!finalSql.isEmpty()) {
                    st.execute(finalSql);
                    ran++;
                }
            }
            st.execute("SET FOREIGN_KEY_CHECKS=1");
        }
        new dao.AuditDAO().log("RESTORE", "Restored from " + source.getFileName() + " (" + ran + " statements)");
        return ran;
    }
}
