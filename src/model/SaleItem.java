package model;

import java.math.BigDecimal;

/** One line in the cart. */
public class SaleItem {

    private final Product product;
    private int quantity;
    private String batchUsed = "";

    // Creates sale item with the supplied values and prepares its required state.
    public SaleItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    private BigDecimal autoDiscount = BigDecimal.ZERO; // from batches marked "Discounted" on the Alerts screen

    // Returns the current auto discount value.
    public BigDecimal getAutoDiscount() { return autoDiscount; }

    // Updates auto discount with the supplied value.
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

    // Returns the current subtotal value.
    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    // Returns the current product value.
    public Product getProduct() { return product; }

    // Returns the current quantity value.
    public int getQuantity() { return quantity; }

    // Updates quantity with the supplied value.
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // Returns the current batch used value.
    public String getBatchUsed() { return batchUsed; }

    // Updates batch used with the supplied value.
    public void setBatchUsed(String batchUsed) { this.batchUsed = batchUsed; }
}
