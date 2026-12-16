package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** A customer purchase made up of sale items. */
public class Sale {

    private final List<SaleItem> items = new ArrayList<>();

    // Handles the add operation for this class.
    public void add(SaleItem item) { items.add(item); }

    // Removes the selected record while enforcing the applicable rules.
    public void remove(int index) { items.remove(index); }

    // Removes the selected record while enforcing the applicable rules.
    public void clear() { items.clear(); }

    // Returns the current items value.
    public List<SaleItem> getItems() { return items; }

    // Returns whether is empty is true.
    public boolean isEmpty() { return items.isEmpty(); }

    // Finds matching records using the supplied search criteria.
    public SaleItem find(int productId) {
        for (SaleItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    private BigDecimal customerPercent = BigDecimal.ZERO; // senior citizen, PWD or custom percent

    // Returns the current customer percent value.
    public BigDecimal getCustomerPercent() { return customerPercent; }

    // Updates customer percent with the supplied value.
    public void setCustomerPercent(BigDecimal percent) { this.customerPercent = percent; }

    /** Price of everything before any discount. */

    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /** Money taken off the whole sale. */

    public BigDecimal getDiscount() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.getDiscount(customerPercent));
        }
        return total;
    }

    /** What the customer pays, after the discount. */

    public BigDecimal getTotal() {
        return getSubtotal().subtract(getDiscount());
    }

    /** The price actually paid for one unit of an item (discount included). */

    public BigDecimal unitPaid(SaleItem item) {
        return item.getSubtotal().subtract(item.getDiscount(customerPercent))
                .divide(BigDecimal.valueOf(item.getQuantity()), 2, java.math.RoundingMode.HALF_UP);
    }

    // Returns the current change value.
    public BigDecimal getChange(BigDecimal cash) {
        return cash.subtract(getTotal());
    }
}
