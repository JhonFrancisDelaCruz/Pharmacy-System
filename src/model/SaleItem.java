package model;

import java.math.BigDecimal;

/** One line in the cart. */
public class SaleItem {

    private final Product product;
    private int quantity;
    private String batchUsed = "";

    public SaleItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    private BigDecimal autoDiscount = BigDecimal.ZERO; // from batches marked "Discounted" on the Alerts screen

    // Retrieves auto discount for the current operation.
    public BigDecimal getAutoDiscount() { return autoDiscount; }
    // Saves or updates auto discount using the supplied values.
    public void setAutoDiscount(BigDecimal autoDiscount) { this.autoDiscount = autoDiscount; }

    /**
     * Money taken off this line. The customer's percent (senior, PWD, custom) and the
     * batch discount are not added together: the customer gets whichever is bigger.
     */
    public BigDecimal getDiscount(BigDecimal customerPercent) {
        BigDecimal fromCustomer = getSubtotal().multiply(customerPercent)
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        return fromCustomer.max(autoDiscount).min(getSubtotal());
    }

    // Retrieves subtotal for the current operation.
    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    // Retrieves product for the current operation.
    public Product getProduct() { return product; }
    // Retrieves quantity for the current operation.
    public int getQuantity() { return quantity; }
    // Saves or updates quantity using the supplied values.
    public void setQuantity(int quantity) { this.quantity = quantity; }
    // Retrieves batch used for the current operation.
    public String getBatchUsed() { return batchUsed; }
    // Saves or updates batch used using the supplied values.
    public void setBatchUsed(String batchUsed) { this.batchUsed = batchUsed; }
}
