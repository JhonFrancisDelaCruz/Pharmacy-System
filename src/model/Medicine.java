package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A medicine: always has an expiry date and cannot be sold once expired. */
public class Medicine extends Product {

    public Medicine(int id, String name, String category, BigDecimal price, int reorderLevel) {
        super(id, name, category, price, reorderLevel);
    }

    @Override
    // Performs requires expiry as part of this class's responsibility.
    public boolean requiresExpiry() {
        return true;
    }

    @Override
    // Checks can sell and returns whether the condition is satisfied.
    public boolean canSell(LocalDate expiry, LocalDate today) {
        return expiry != null && !expiry.isBefore(today);
    }
}
