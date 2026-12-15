package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** The shelves of the shelf map. Each shelf has a name such as A1, A2 or B3 (rack letter + number). */
public class ShelfDAO {

    /** One shelf, for example rack "A" number 2 is shelf "A2". */
    public static class Shelf {

        private final String rack;
        private final int number;

        public Shelf(String rack, int number) {
            this.rack = rack;
            this.number = number;
        }

        // Retrieves rack for the current operation.
        public String getRack() { return rack; }
        // Retrieves number for the current operation.
        public int getNumber() { return number; }

        // Retrieves code for the current operation.
        public String getCode() {
            return rack + number;
        }

        @Override
        // Performs to string as part of this class's responsibility.
        public String toString() {
            return getCode();
        }
    }

    private static boolean ready;

    /** Creates the shelves table the first time it is needed, so older databases keep working. */
    // Performs prepare as part of this class's responsibility.
    private static synchronized void prepare(Connection con) throws SQLException {
        if (ready) {
            return;
        }
        try (Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS shelves ("
                    + "rack CHAR(1) NOT NULL, number TINYINT NOT NULL, PRIMARY KEY (rack, number))");
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM shelves")) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    st.executeUpdate("INSERT INTO shelves (rack, number) VALUES "
                            + "('A',1),('A',2),('A',3),('A',4),('B',1),('B',2),('B',3),('B',4),"
                            + "('C',1),('C',2),('C',3),('C',4),('D',1),('D',2),('D',3),('D',4)");
                }
            }
            // a medicine can never sit on a shelf that does not exist
            st.executeUpdate("INSERT IGNORE INTO shelves (rack, number) SELECT DISTINCT rack, shelf_level "
                    + "FROM products WHERE rack IS NOT NULL AND shelf_level IS NOT NULL AND shelf_level > 0");
        }
        ready = true;
    }

    // Retrieves all for the current operation.
    public List<Shelf> findAll() throws SQLException {
        List<Shelf> list = new ArrayList<>();
        try (Connection con = DBconnection.getConnection()) {
            prepare(con);
            try (Statement st = con.createStatement();
                    ResultSet rs = st.executeQuery("SELECT rack, number FROM shelves ORDER BY rack, number")) {
                while (rs.next()) {
                    list.add(new Shelf(rs.getString(1), rs.getInt(2)));
                }
            }
        }
        return list;
    }

    /** Adds a shelf. Returns false when it already exists. */
    // Performs add as part of this class's responsibility.
    public boolean add(String rack, int number) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            prepare(con);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT IGNORE INTO shelves (rack, number) VALUES (?, ?)")) {
                ps.setString(1, rack);
                ps.setInt(2, number);
                return ps.executeUpdate() > 0;
            }
        }
    }

    /** Removes a shelf that has no medicine on it. Returns false when medicines are still there. */
    // Removes the requested  while preserving related data rules.
    public boolean remove(String rack, int number) throws SQLException {
        util.Session.requireAdmin();
        try (Connection con = DBconnection.getConnection()) {
            prepare(con);
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM products WHERE active = 1 AND rack = ? AND shelf_level = ?")) {
                check.setString(1, rack);
                check.setInt(2, number);
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM shelves WHERE rack = ? AND number = ?")) {
                ps.setString(1, rack);
                ps.setInt(2, number);
                ps.executeUpdate();
                return true;
            }
        }
    }
}
