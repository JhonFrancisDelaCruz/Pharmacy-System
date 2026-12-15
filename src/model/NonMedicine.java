package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Items such as cotton or masks. The expiry date is optional. */
public class NonMedicine extends Product {

    public static final String CATEGORY = "Non-medicine";

    public NonMedicine(int id, String name, BigDecimal price, int reorderLevel) {
        super(id, name, CATEGORY, price, reorderLevel);
    }

    @Override
    // Performs requires expiry as part of this class's responsibility.
    public boolean requiresExpiry() {
        return false;
    }

    @Override
    // Checks can sell and returns whether the condition is satisfied.
    public boolean canSell(LocalDate expiry, LocalDate today) {
        return expiry == null || !expiry.isBefore(today);
    }
}
