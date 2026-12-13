package model;

import java.util.List;
import java.util.Set;

/**
 * Role is kept for database compatibility only.
 * Simple login/sign-up does not ask the user to pick a role; new accounts are
 * stored as PHARMACIST and the main window shows every screen to all users.
 */
public enum Role {

    PHARMACIST("Pharmacist", "Dashboard",
            Set.of("Dashboard", "Alerts", "Medicines", "Shelf map", "Reorder", "Suppliers",
                    "Sales", "Bundles", "Reports", "Settings")),
    // Same screens as pharmacist so leftover CASHIER accounts still work with simple login.
    CASHIER("Cashier", "Dashboard",
            Set.of("Dashboard", "Alerts", "Medicines", "Shelf map", "Reorder", "Suppliers",
                    "Sales", "Bundles", "Reports", "Settings"));

    private final String label;
    private final String home;
    private final Set<String> screens;

    Role(String label, String home, Set<String> screens) {
        this.label = label;
        this.home = home;
        this.screens = screens;
    }

    public String getLabel() { return label; }
    public String getHomeScreen() { return home; }
    public boolean canOpen(String screen) { return screens.contains(screen); }

    public static List<Role> allRoles() {
        return List.of(PHARMACIST, CASHIER);
    }

    public static List<Role> staffRoles() {
        return allRoles();
    }

    public static Role fromDb(String value) {
        String v = value == null ? "" : value.trim().toUpperCase();
        if ("ADMIN".equals(v)) {
            return PHARMACIST; // legacy
        }
        try {
            return valueOf(v);
        } catch (IllegalArgumentException e) {
            return PHARMACIST;
        }
    }

    @Override
    public String toString() { return label; }
}
