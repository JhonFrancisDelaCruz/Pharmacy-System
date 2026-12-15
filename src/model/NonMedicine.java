package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Items such as cotton or masks. The expiry date is optional. */
public class NonMedicine extends Product {

    public static final String CATEGORY = "Non-medicine";

    // Creates non medicine with the supplied values and prepares its required state.
    public NonMedicine(int id, String name, BigDecimal price, int reorderLevel) {
        super(id, name, CATEGORY, price, reorderLevel);
    }

    @Override

    // Handles the requires expiry operation for this class.
    public boolean requiresExpiry() {
        return false;
    }

    @Override

    // Returns whether can sell is true.
    public boolean canSell(LocalDate expiry, LocalDate today) {
        return expiry == null || !expiry.isBefore(today);
    }
}
