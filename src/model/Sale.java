package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** A customer purchase made up of sale items. */
public class Sale {

    private final List<SaleItem> items = new ArrayList<>();

    // Performs add as part of this class's responsibility.
    public void add(SaleItem item) { items.add(item); }
    // Removes the requested  while preserving related data rules.
    public void remove(int index) { items.remove(index); }
    // Removes the requested  while preserving related data rules.
    public void clear() { items.clear(); }
    // Retrieves items for the current operation.
    public List<SaleItem> getItems() { return items; }
    // Checks is empty and returns whether the condition is satisfied.
    public boolean isEmpty() { return items.isEmpty(); }

    // Retrieves  for the current operation.
    public SaleItem find(int productId) {
        for (SaleItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    private BigDecimal customerPercent = BigDecimal.ZERO; // senior citizen, PWD or custom percent

    // Retrieves customer percent for the current operation.
    public BigDecimal getCustomerPercent() { return customerPercent; }
    // Saves or updates customer percent using the supplied values.
    public void setCustomerPercent(BigDecimal percent) { this.customerPercent = percent; }

    /** Price of everything before any discount. */
    // Retrieves subtotal for the current operation.
    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /** Money taken off the whole sale. */
    // Retrieves discount for the current operation.
    public BigDecimal getDiscount() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.getDiscount(customerPercent));
        }
        return total;
    }

    /** What the customer pays, after the discount. */
    // Retrieves total for the current operation.
    public BigDecimal getTotal() {
        return getSubtotal().subtract(getDiscount());
    }

    /** The price actually paid for one unit of an item (discount included). */
    // Performs unit paid as part of this class's responsibility.
    public BigDecimal unitPaid(SaleItem item) {
        return item.getSubtotal().subtract(item.getDiscount(customerPercent))
                .divide(BigDecimal.valueOf(item.getQuantity()), 2, java.math.RoundingMode.HALF_UP);
    }

    // Retrieves change for the current operation.
    public BigDecimal getChange(BigDecimal cash) {
        return cash.subtract(getTotal());
    }
}
