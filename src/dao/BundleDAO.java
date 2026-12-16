package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Bundle;
import model.Product;

/** Saves and loads bundles such as the "Fever kit". */
public class BundleDAO {

    // Finds matching records using the supplied search criteria.
    public List<Bundle> findAll() throws SQLException {
        List<Bundle> list = new ArrayList<>();
        List<Product> products = new ProductDAO().search("");
        try (Connection con = DBconnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT bundle_id, name FROM bundles ORDER BY bundle_id");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Bundle(rs.getInt(1), rs.getString(2)));
                }
            }
            for (Bundle bundle : list) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT product_id, quantity FROM bundle_items WHERE bundle_id = ? ORDER BY bundle_item_id")) {
                    ps.setInt(1, bundle.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            for (Product p : products) { // deleted products are skipped
                                if (p.getId() == rs.getInt(1)) {
                                    bundle.getItems().add(new Bundle.Item(p, rs.getInt(2)));
                                }
                            }
                        }
                    }
                }
            }
        }
        return list;
    }

    /** Inserts a new bundle (id 0) or replaces the items of an existing one. */

    public void save(Bundle bundle) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (bundle.getId() == 0) {
                    try (PreparedStatement ps = con.prepareStatement("INSERT INTO bundles (name) VALUES (?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, bundle.getName());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            bundle.setId(keys.getInt(1));
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement("UPDATE bundles SET name = ? WHERE bundle_id = ?")) {
                        ps.setString(1, bundle.getName());
                        ps.setInt(2, bundle.getId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement("DELETE FROM bundle_items WHERE bundle_id = ?")) {
                        ps.setInt(1, bundle.getId());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bundle_items (bundle_id, product_id, quantity) VALUES (?, ?, ?)")) {
                    for (Bundle.Item item : bundle.getItems()) {
                        ps.setInt(1, bundle.getId());
                        ps.setInt(2, item.getProduct().getId());
                        ps.setInt(3, item.getQuantity());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Removes the selected  while enforcing the applicable rules.
    public void delete(int bundleId) throws SQLException {
        util.Session.requireAdmin();
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Remove dependent rows first so deletion works without ON DELETE CASCADE.
                try (PreparedStatement items = con.prepareStatement(
                        "DELETE FROM bundle_items WHERE bundle_id = ?")) {
                    items.setInt(1, bundleId);
                    items.executeUpdate();
                }
                try (PreparedStatement bundle = con.prepareStatement(
                        "DELETE FROM bundles WHERE bundle_id = ?")) {
                    bundle.setInt(1, bundleId);
                    int deleted = bundle.executeUpdate();
                    if (deleted == 0) {
                        con.rollback();
                        return;
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
