package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** A ready-made group of products that is sold with one click. */
public class Bundle {

    /** One product and how many of it are in the bundle. */
    public static class Item {
        private final Product product;
        private int quantity;

        public Item(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        // Retrieves product for the current operation.
        public Product getProduct() { return product; }
        // Retrieves quantity for the current operation.
        public int getQuantity() { return quantity; }
        // Saves or updates quantity using the supplied values.
        public void setQuantity(int quantity) { this.quantity = quantity; }

        // Retrieves subtotal for the current operation.
        public BigDecimal getSubtotal() {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }

    private int id;
    private String name;
    private final List<Item> items = new ArrayList<>();

    public Bundle(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Retrieves total for the current operation.
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    // Retrieves id for the current operation.
    public int getId() { return id; }
    // Saves or updates id using the supplied values.
    public void setId(int id) { this.id = id; }
    // Retrieves name for the current operation.
    public String getName() { return name; }
    // Saves or updates name using the supplied values.
    public void setName(String name) { this.name = name; }
    // Retrieves items for the current operation.
    public List<Item> getItems() { return items; }

    @Override
    // Performs to string as part of this class's responsibility.
    public String toString() {
        return name;
    }
}
