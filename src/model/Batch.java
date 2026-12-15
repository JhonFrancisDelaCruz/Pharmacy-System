package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One delivery of a product, with its own quantity and expiry date. */
public class Batch {

    public static final int NEAR_EXPIRY_DAYS = 90;
    public static final int SLOW_EXPIRY_DAYS = 180;
    public static final int SLOW_SALES_DAYS = 90;

    private int id;
    private int productId;
    private int supplierId;
    private String batchNumber;
    private int quantity;
    private LocalDate expiryDate; // null = does not expire
    private String productName = "";

    // Creates batch with the supplied values and prepares its required state.
    public Batch(int id, int productId, int supplierId, String batchNumber, int quantity, LocalDate expiryDate) {
        this.id = id;
        this.productId = productId;
        this.supplierId = supplierId;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    // Returns whether is expired is true.
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    // Returns whether is near expiry is true.
    public boolean isNearExpiry() {
        return expiryDate != null && !isExpired()
                && ChronoUnit.DAYS.between(LocalDate.now(), expiryDate) <= NEAR_EXPIRY_DAYS;
    }

    /** Slow-moving: still sellable, expires within 180 days and its medicine had no sale in 90 days. */

    public boolean isSlowMoving(boolean noRecentSales) {
        return noRecentSales && !isExpired() && quantity > 0 && expiryDate != null
                && !expiryDate.isAfter(LocalDate.now().plusDays(SLOW_EXPIRY_DAYS));
    }

    // Returns the current id value.
    public int getId() { return id; }

    // Returns the current product id value.
    public int getProductId() { return productId; }

    // Updates product id with the supplied value.
    public void setProductId(int productId) { this.productId = productId; }

    // Returns the current supplier id value.
    public int getSupplierId() { return supplierId; }

    // Returns the current batch number value.
    public String getBatchNumber() { return batchNumber; }

    // Returns the current quantity value.
    public int getQuantity() { return quantity; }

    // Returns the current expiry date value.
    public LocalDate getExpiryDate() { return expiryDate; }

    // Returns the current product name value.
    public String getProductName() { return productName; }

    // Updates product name with the supplied value.
    public void setProductName(String productName) { this.productName = productName; }

    @Override

    // Handles the to string operation for this class.
    public String toString() {
        return batchNumber + " (qty " + quantity + ")";
    }
}
