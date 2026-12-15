package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Customer requests that could not be sold because the medicine was out of stock. */
public class MissedSaleDAO {

    /** productId may be 0 when the medicine is not in the system at all. */
    // Performs log as part of this class's responsibility.
    public void log(int productId, String medicineName, int quantity) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO missed_sales (product_id, medicine_name, quantity) VALUES (?, ?, ?)")) {
            if (productId == 0) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, productId);
            }
            ps.setString(2, medicineName.trim());
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
    }

    // Performs count as part of this class's responsibility.
    public int count(YearMonth month) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) FROM missed_sales WHERE noted_at >= ? AND noted_at < ?")) {
            range(ps, month);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Rows of {medicine, times asked, suggestion}, most asked first. */
    // Performs top as part of this class's responsibility.
    public List<Object[]> top(YearMonth month) throws SQLException {
        String sql = "SELECT medicine_name, COUNT(*) FROM missed_sales WHERE noted_at >= ? AND noted_at < ? "
                + "GROUP BY medicine_name ORDER BY COUNT(*) DESC, medicine_name LIMIT 10";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            range(ps, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int times = rs.getInt(2);
                    rows.add(new Object[]{rs.getString(1), times, times >= 5 ? "Order now" : "Consider"});
                }
            }
        }
        return rows;
    }

    // Performs range as part of this class's responsibility.
    private void range(PreparedStatement ps, YearMonth month) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(month.atDay(1).atStartOfDay()));
        ps.setTimestamp(2, Timestamp.valueOf(month.plusMonths(1).atDay(1).atStartOfDay()));
    }
}
