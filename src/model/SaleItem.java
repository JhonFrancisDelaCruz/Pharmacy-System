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

    public BigDecimal getAutoDiscount() { return autoDiscount; }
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

    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getBatchUsed() { return batchUsed; }
    public void setBatchUsed(String batchUsed) { this.batchUsed = batchUsed; }
}
