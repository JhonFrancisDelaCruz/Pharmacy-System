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

        // Creates item with the supplied values and prepares its required state.
        public Item(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        // Returns the current product value.
        public Product getProduct() { return product; }

        // Returns the current quantity value.
        public int getQuantity() { return quantity; }

        // Updates quantity with the supplied value.
        public void setQuantity(int quantity) { this.quantity = quantity; }

        // Returns the current subtotal value.
        public BigDecimal getSubtotal() {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }

    private int id;
    private String name;
    private final List<Item> items = new ArrayList<>();

    // Creates bundle with the supplied values and prepares its required state.
    public Bundle(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Returns the current total value.
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    // Returns the current id value.
    public int getId() { return id; }

    // Updates id with the supplied value.
    public void setId(int id) { this.id = id; }

    // Returns the current name value.
    public String getName() { return name; }

    // Updates name with the supplied value.
    public void setName(String name) { this.name = name; }

    // Returns the current items value.
    public List<Item> getItems() { return items; }

    @Override

    // Handles the to string operation for this class.
    public String toString() {
        return name;
    }
}
