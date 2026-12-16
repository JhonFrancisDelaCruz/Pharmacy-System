package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Receipt;

/** Reads completed sales for receipt viewing and reprinting. */
public class ReceiptDAO {

    /** Returns the newest saved receipts first. */
    public List<Receipt> recentReceipts() throws SQLException {
        String sql = "SELECT s.sale_id, s.sale_date, u.full_name, s.total, s.cash "
                + "FROM sales s JOIN users u ON u.user_id = s.user_id "
                + "ORDER BY s.sale_date DESC, s.sale_id DESC LIMIT 200";
        List<Receipt> receipts = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp date = rs.getTimestamp("sale_date");
                receipts.add(new Receipt(rs.getInt("sale_id"),
                        date == null ? null : date.toLocalDateTime(),
                        rs.getString("full_name"), rs.getBigDecimal("total"),
                        rs.getBigDecimal("cash")));
            }
        }
        return receipts;
    }

    /** Loads a saved receipt and its exact sold lines. */
    public Receipt findById(int saleId) throws SQLException {
        String header = "SELECT s.sale_id, s.sale_date, u.full_name, s.total, s.cash "
                + "FROM sales s JOIN users u ON u.user_id = s.user_id WHERE s.sale_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(header)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Timestamp date = rs.getTimestamp("sale_date");
                Receipt receipt = new Receipt(rs.getInt("sale_id"),
                        date == null ? null : date.toLocalDateTime(),
                        rs.getString("full_name"), rs.getBigDecimal("total"),
                        rs.getBigDecimal("cash"));
                String lines = "SELECT p.name, b.batch_number, i.quantity, i.price "
                        + "FROM sale_items i JOIN batches b ON b.batch_id = i.batch_id "
                        + "JOIN products p ON p.product_id = b.product_id "
                        + "WHERE i.sale_id = ? ORDER BY i.sale_item_id";
                try (PreparedStatement items = con.prepareStatement(lines)) {
                    items.setInt(1, saleId);
                    try (ResultSet itemRows = items.executeQuery()) {
                        while (itemRows.next()) {
                            receipt.addItem(new Receipt.Line(itemRows.getString(1),
                                    itemRows.getString(2), itemRows.getInt(3),
                                    itemRows.getBigDecimal(4)));
                        }
                    }
                }
                return receipt;
            }
        }
    }
}
