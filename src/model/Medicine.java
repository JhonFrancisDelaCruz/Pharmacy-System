package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A medicine: always has an expiry date and cannot be sold once expired. */
public class Medicine extends Product {

    // Creates medicine with the supplied values and prepares its required state.
    public Medicine(int id, String name, String category, BigDecimal price, int reorderLevel) {
        super(id, name, category, price, reorderLevel);
    }

    @Override

    // Handles the requires expiry operation for this class.
    public boolean requiresExpiry() {
        return true;
    }

    @Override

    // Returns whether can sell is true.
    public boolean canSell(LocalDate expiry, LocalDate today) {
        return expiry != null && !expiry.isBefore(today);
    }
}
