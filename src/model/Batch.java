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

    public Batch(int id, int productId, int supplierId, String batchNumber, int quantity, LocalDate expiryDate) {
        this.id = id;
        this.productId = productId;
        this.supplierId = supplierId;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    // Checks is expired and returns whether the condition is satisfied.
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    // Checks is near expiry and returns whether the condition is satisfied.
    public boolean isNearExpiry() {
        return expiryDate != null && !isExpired()
                && ChronoUnit.DAYS.between(LocalDate.now(), expiryDate) <= NEAR_EXPIRY_DAYS;
    }

    /** Slow-moving: still sellable, expires within 180 days and its medicine had no sale in 90 days. */
    // Checks is slow moving and returns whether the condition is satisfied.
    public boolean isSlowMoving(boolean noRecentSales) {
        return noRecentSales && !isExpired() && quantity > 0 && expiryDate != null
                && !expiryDate.isAfter(LocalDate.now().plusDays(SLOW_EXPIRY_DAYS));
    }

    // Retrieves id for the current operation.
    public int getId() { return id; }
    // Retrieves product id for the current operation.
    public int getProductId() { return productId; }
    // Saves or updates product id using the supplied values.
    public void setProductId(int productId) { this.productId = productId; }
    // Retrieves supplier id for the current operation.
    public int getSupplierId() { return supplierId; }
    // Retrieves batch number for the current operation.
    public String getBatchNumber() { return batchNumber; }
    // Retrieves quantity for the current operation.
    public int getQuantity() { return quantity; }
    // Retrieves expiry date for the current operation.
    public LocalDate getExpiryDate() { return expiryDate; }
    // Retrieves product name for the current operation.
    public String getProductName() { return productName; }
    // Saves or updates product name using the supplied values.
    public void setProductName(String productName) { this.productName = productName; }

    @Override
    // Performs to string as part of this class's responsibility.
    public String toString() {
        return batchNumber + " (qty " + quantity + ")";
    }
}
