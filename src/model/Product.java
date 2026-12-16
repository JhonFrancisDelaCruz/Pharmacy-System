package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Abstract parent of everything the pharmacy sells. */
public abstract class Product {

    private int id;
    private String name;
    private String category;
    private BigDecimal price;
    private int reorderLevel;
    private int stock; // sellable quantity (not expired)
    private String rack;      // A-D, or null when not placed yet
    private int shelfLevel;   // 1-4, 0 when not placed yet

    // Creates product with the supplied values and prepares its required state.
    protected Product(int id, String name, String category, BigDecimal price, int reorderLevel) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.reorderLevel = reorderLevel;
    }

    /** Creates the correct subclass for a category. */

    public static Product create(int id, String name, String category, BigDecimal price, int reorderLevel) {
        if (NonMedicine.CATEGORY.equalsIgnoreCase(category)) {
            return new NonMedicine(id, name, price, reorderLevel);
        }
        return new Medicine(id, name, category, price, reorderLevel);
    }

    /** True if this kind of product must have an expiry date. */

    public abstract boolean requiresExpiry();

    /** True if a batch with this expiry date may be sold today. */

    public abstract boolean canSell(LocalDate expiry, LocalDate today);

    // Returns whether is low stock is true.
    public boolean isLowStock() {
        return stock <= reorderLevel;
    }

    // Returns the current code value.
    public String getCode() {
        return String.format("M%03d", id);
    }

    // Returns the current id value.
    public int getId() { return id; }

    // Updates id with the supplied value.
    public void setId(int id) { this.id = id; }

    // Returns the current name value.
    public String getName() { return name; }

    // Updates name with the supplied value.
    public void setName(String name) { this.name = name; }

    // Returns the current category value.
    public String getCategory() { return category; }

    // Updates category with the supplied value.
    public void setCategory(String category) { this.category = category; }

    // Returns the current price value.
    public BigDecimal getPrice() { return price; }

    // Updates price with the supplied value.
    public void setPrice(BigDecimal price) { this.price = price; }

    // Returns the current reorder level value.
    public int getReorderLevel() { return reorderLevel; }

    // Updates reorder level with the supplied value.
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    // Returns the current rack value.
    public String getRack() { return rack; }

    // Returns the current shelf level value.
    public int getShelfLevel() { return shelfLevel; }

    // Updates location with the supplied value.
    public void setLocation(String rack, int shelfLevel) {
        this.rack = rack;
        this.shelfLevel = shelfLevel;
    }

    /** Shelf name, for example "B2" (rack B, shelf 2). */

    public String getLocation() {
        return rack == null || shelfLevel == 0 ? "-" : rack + shelfLevel;
    }

    // Returns the current stock value.
    public int getStock() { return stock; }

    // Updates stock with the supplied value.
    public void setStock(int stock) { this.stock = stock; }

    @Override

    // Handles the to string operation for this class.
    public String toString() {
        return name;
    }
}
