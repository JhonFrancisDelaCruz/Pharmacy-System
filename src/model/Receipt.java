package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A saved receipt header and its purchased items. */
public class Receipt {
    private final int saleId;
    private final LocalDateTime saleDate;
    private final String cashier;
    private final BigDecimal total;
    private final BigDecimal cash;
    private final List<Line> items = new ArrayList<>();

    public Receipt(int saleId, LocalDateTime saleDate, String cashier,
            BigDecimal total, BigDecimal cash) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.cashier = cashier;
        this.total = total;
        this.cash = cash;
    }

    public int getSaleId() { return saleId; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public String getCashier() { return cashier; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getCash() { return cash; }
    public BigDecimal getChange() { return cash.subtract(total); }
    public List<Line> getItems() { return List.copyOf(items); }
    public void addItem(Line item) { items.add(item); }

    @Override
    public String toString() {
        return "#" + saleId + "  " + saleDate + "  ₱" + total;
    }

    public static class Line {
        private final String medicine;
        private final String batch;
        private final int quantity;
        private final BigDecimal unitPrice;

        public Line(String medicine, String batch, int quantity, BigDecimal unitPrice) {
            this.medicine = medicine;
            this.batch = batch;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getMedicine() { return medicine; }
        public String getBatch() { return batch; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getAmount() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    }
}
