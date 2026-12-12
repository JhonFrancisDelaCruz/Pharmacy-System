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

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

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

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Item> getItems() { return items; }

    @Override
    public String toString() {
        return name;
    }
}
