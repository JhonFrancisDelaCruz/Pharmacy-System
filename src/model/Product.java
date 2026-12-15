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
    // Prepares create and its required components.
    public static Product create(int id, String name, String category, BigDecimal price, int reorderLevel) {
        if (NonMedicine.CATEGORY.equalsIgnoreCase(category)) {
            return new NonMedicine(id, name, price, reorderLevel);
        }
        return new Medicine(id, name, category, price, reorderLevel);
    }

    /** True if this kind of product must have an expiry date. */
    // Performs requires expiry as part of this class's responsibility.
    public abstract boolean requiresExpiry();

    /** True if a batch with this expiry date may be sold today. */
    // Checks can sell and returns whether the condition is satisfied.
    public abstract boolean canSell(LocalDate expiry, LocalDate today);

    // Checks is low stock and returns whether the condition is satisfied.
    public boolean isLowStock() {
        return stock <= reorderLevel;
    }

    // Retrieves code for the current operation.
    public String getCode() {
        return String.format("M%03d", id);
    }

    // Retrieves id for the current operation.
    public int getId() { return id; }
    // Saves or updates id using the supplied values.
    public void setId(int id) { this.id = id; }
    // Retrieves name for the current operation.
    public String getName() { return name; }
    // Saves or updates name using the supplied values.
    public void setName(String name) { this.name = name; }
    // Retrieves category for the current operation.
    public String getCategory() { return category; }
    // Saves or updates category using the supplied values.
    public void setCategory(String category) { this.category = category; }
    // Retrieves price for the current operation.
    public BigDecimal getPrice() { return price; }
    // Saves or updates price using the supplied values.
    public void setPrice(BigDecimal price) { this.price = price; }
    // Retrieves reorder level for the current operation.
    public int getReorderLevel() { return reorderLevel; }
    // Saves or updates reorder level using the supplied values.
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    // Retrieves rack for the current operation.
    public String getRack() { return rack; }
    // Retrieves shelf level for the current operation.
    public int getShelfLevel() { return shelfLevel; }
    // Saves or updates location using the supplied values.
    public void setLocation(String rack, int shelfLevel) {
        this.rack = rack;
        this.shelfLevel = shelfLevel;
    }

    /** Shelf name, for example "B2" (rack B, shelf 2). */
    // Retrieves location for the current operation.
    public String getLocation() {
        return rack == null || shelfLevel == 0 ? "-" : rack + shelfLevel;
    }

    // Retrieves stock for the current operation.
    public int getStock() { return stock; }
    // Saves or updates stock using the supplied values.
    public void setStock(int stock) { this.stock = stock; }

    @Override
    // Performs to string as part of this class's responsibility.
    public String toString() {
        return name;
    }
}
