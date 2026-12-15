package dao;

import db.DBconnection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Batch;
import model.Product;

/** Builds the smart reorder list and saves purchase orders. */
public class ReorderDAO {

    /** Buying cost is estimated at 70% of the selling price (the system does not store cost). */
    public static final BigDecimal COST_RATE = new BigDecimal("0.70");
    /** The list suggests enough stock for about this many days of selling. */
    public static final int COVER_DAYS = 30;

    /** One line of the reorder list. */
    public static class Suggestion {
        public int productId;
        public String name;
        public int stock;
        public double perWeek;
        public int missedAsks;
        public int quantity;
        public int supplierId;
        public String supplierName = "-";
        public String reason;
        public BigDecimal unitCost;

        // Performs cost as part of this class's responsibility.
        public BigDecimal cost() {
            return unitCost.multiply(BigDecimal.valueOf(quantity));
        }

        // Checks can order and returns whether the condition is satisfied.
        public boolean canOrder() {
            return quantity > 0 && supplierId != 0;
        }
    }

    // Performs suggestions as part of this class's responsibility.
    public List<Suggestion> suggestions() throws SQLException {
        List<Product> products = new ProductDAO().search("");
        Map<Integer, Integer> sold = sums("SELECT b.product_id, SUM(i.quantity) FROM sale_items i "
                + "JOIN sales s ON s.sale_id = i.sale_id JOIN batches b ON b.batch_id = i.batch_id "
                + "WHERE s.sale_date >= ? GROUP BY b.product_id", LocalDate.now().minusDays(28));
        Map<Integer, Integer> missedQty = sums("SELECT product_id, SUM(quantity) FROM missed_sales "
                + "WHERE product_id IS NOT NULL AND noted_at >= ? GROUP BY product_id", LocalDate.now().minusDays(30));
        Map<Integer, Integer> missedAsks = sums("SELECT product_id, COUNT(*) FROM missed_sales "
                + "WHERE product_id IS NOT NULL AND noted_at >= ? GROUP BY product_id", LocalDate.now().minusDays(30));
        Map<Integer, Integer> ordered = sums("SELECT i.product_id, SUM(i.quantity) FROM purchase_order_items i "
                + "JOIN purchase_orders o ON o.po_id = i.po_id WHERE o.created_at >= ? GROUP BY i.product_id",
                LocalDate.now().minusDays(7));
        Map<Integer, Object[]> suppliers = suppliers();

        Map<Integer, int[]> batchCount = new HashMap<>(); // {sellable batches, near-expiry batches}
        for (Batch b : new BatchDAO().findInStock()) {
            if (!b.isExpired()) {
                int[] counts = batchCount.computeIfAbsent(b.getProductId(), k -> new int[2]);
                counts[0]++;
                if (b.isNearExpiry()) {
                    counts[1]++;
                }
            }
        }

        List<Suggestion> list = new ArrayList<>();
        for (Product p : products) {
            int asks = missedAsks.getOrDefault(p.getId(), 0);
            if (!p.isLowStock() && asks == 0) {
                continue;
            }
            Suggestion s = new Suggestion();
            s.productId = p.getId();
            s.name = p.getName();
            s.stock = p.getStock();
            s.perWeek = sold.getOrDefault(p.getId(), 0) / 4.0;
            s.missedAsks = asks;
            s.unitCost = p.getPrice().multiply(COST_RATE).setScale(2, RoundingMode.HALF_UP);
            Object[] supplier = suppliers.get(p.getId());
            if (supplier != null) {
                s.supplierId = (Integer) supplier[0];
                s.supplierName = (String) supplier[1];
            }
            int[] counts = batchCount.get(p.getId());
            int target = Math.max((int) Math.ceil(s.perWeek * COVER_DAYS / 7.0), p.getReorderLevel())
                    + missedQty.getOrDefault(p.getId(), 0);
            if (ordered.containsKey(p.getId())) {
                s.reason = "Already ordered";
            } else if (s.stock > 0 && counts != null && counts[0] == counts[1]) {
                s.reason = "Near expiry, sell first";
            } else {
                s.quantity = Math.max(0, target - s.stock);
                s.reason = s.stock == 0 ? "Out of stock" : p.isLowStock() ? "Low stock" : "Missed requests";
                if (s.quantity == 0) {
                    continue;
                }
            }
            list.add(s);
        }
        list.sort((a, b) -> Integer.compare(b.quantity, a.quantity));
        return list;
    }

    /** Saves one purchase order per supplier. Returns how many orders were made. */
    // Prepares create orders and its required components.
    public int createOrders(List<Suggestion> chosen) throws SQLException {
        Map<Integer, List<Suggestion>> bySupplier = new LinkedHashMap<>();
        for (Suggestion s : chosen) {
            if (s.canOrder()) {
                bySupplier.computeIfAbsent(s.supplierId, k -> new ArrayList<>()).add(s);
            }
        }
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (Map.Entry<Integer, List<Suggestion>> entry : bySupplier.entrySet()) {
                    BigDecimal total = BigDecimal.ZERO;
                    for (Suggestion s : entry.getValue()) {
                        total = total.add(s.cost());
                    }
                    int poId;
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO purchase_orders (supplier_id, total) VALUES (?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, entry.getKey());
                        ps.setBigDecimal(2, total);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            poId = keys.getInt(1);
                        }
                    }
                    try (PreparedStatement ps = con.prepareStatement("INSERT INTO purchase_order_items "
                            + "(po_id, product_id, quantity, unit_cost) VALUES (?, ?, ?, ?)")) {
                        for (Suggestion s : entry.getValue()) {
                            ps.setInt(1, poId);
                            ps.setInt(2, s.productId);
                            ps.setInt(3, s.quantity);
                            ps.setBigDecimal(4, s.unitCost);
                            ps.executeUpdate();
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
        return bySupplier.size();
    }

    /** Supplier of the newest batch of each product: {id, name}. */
    // Performs suppliers as part of this class's responsibility.
    private Map<Integer, Object[]> suppliers() throws SQLException {
        String sql = "SELECT b.product_id, s.supplier_id, s.name FROM batches b "
                + "JOIN suppliers s ON s.supplier_id = b.supplier_id "
                + "WHERE b.batch_id IN (SELECT MAX(batch_id) FROM batches GROUP BY product_id)";
        Map<Integer, Object[]> map = new HashMap<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt(1), new Object[]{rs.getInt(2), rs.getString(3)});
            }
        }
        return map;
    }

    // Performs sums as part of this class's responsibility.
    private Map<Integer, Integer> sums(String sql, LocalDate since) throws SQLException {
        Map<Integer, Integer> map = new HashMap<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(since));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt(1), rs.getInt(2));
                }
            }
        }
        return map;
    }
}
