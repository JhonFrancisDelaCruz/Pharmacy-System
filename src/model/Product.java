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

    public boolean isLowStock() {
        return stock <= reorderLevel;
    }

    public String getCode() {
        return String.format("M%03d", id);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public String getRack() { return rack; }
    public int getShelfLevel() { return shelfLevel; }
    public void setLocation(String rack, int shelfLevel) {
        this.rack = rack;
        this.shelfLevel = shelfLevel;
    }

    /** Shelf location as text, for example "Rack B, L2". */
    public String getLocation() {
        return rack == null || shelfLevel == 0 ? "-" : "Rack " + rack + ", L" + shelfLevel;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return name;
    }
}
