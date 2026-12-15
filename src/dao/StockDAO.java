package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import model.Batch;

/** Slow-moving stock and what the owner did about it. */
public class StockDAO {

    /** Ids of products that had no sale in the last 90 days. */
    // Performs products without recent sales as part of this class's responsibility.
    public Set<Integer> productsWithoutRecentSales() throws SQLException {
        String sql = "SELECT p.product_id FROM products p WHERE p.active = 1 AND p.product_id NOT IN ("
                + "SELECT b.product_id FROM sale_items i JOIN sales s ON s.sale_id = i.sale_id "
                + "JOIN batches b ON b.batch_id = i.batch_id WHERE s.sale_date >= ?)";
        Set<Integer> ids = new HashSet<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now().minusDays(Batch.SLOW_SALES_DAYS)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    /** Remembers what was done with a batch, for example "Discount 30%". */
    // Performs log action as part of this class's responsibility.
    public void logAction(int batchId, String action) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO stock_actions (batch_id, action) VALUES (?, ?)")) {
            ps.setInt(1, batchId);
            ps.setString(2, action);
            ps.executeUpdate();
        }
    }

    /** Batches that were marked "Discounted N%" on the Alerts screen: batch id to N. */
    // Performs discount percents as part of this class's responsibility.
    public Map<Integer, Integer> discountPercents() throws SQLException {
        String sql = "SELECT a.batch_id, a.action FROM stock_actions a WHERE a.action LIKE 'Discounted %' "
                + "AND a.action_id = (SELECT MAX(action_id) FROM stock_actions "
                + "WHERE batch_id = a.batch_id AND action LIKE 'Discounted %')";
        Map<Integer, Integer> map = new HashMap<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    map.put(rs.getInt(1), Integer.parseInt(rs.getString(2).replaceAll("\\D", "")));
                } catch (NumberFormatException e) {
                    // not a number, so no automatic discount
                }
            }
        }
        return map;
    }

    /** The latest action for each batch, by batch id. */
    // Performs latest actions as part of this class's responsibility.
    public Map<Integer, String> latestActions() throws SQLException {
        String sql = "SELECT a.batch_id, a.action FROM stock_actions a WHERE a.action_id = "
                + "(SELECT MAX(action_id) FROM stock_actions WHERE batch_id = a.batch_id)";
        Map<Integer, String> map = new HashMap<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt(1), rs.getString(2));
            }
        }
        return map;
    }
}
