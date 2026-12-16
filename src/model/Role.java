package model;
import java.util.List;
import java.util.Set;
/** Application roles. Legacy database values are normalized by fromDb(). */
public enum Role {
    ADMIN("Admin","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Receipts","Suppliers","Reports","Reorder","Shelf map","Bundles","Settings","User Management","Audit Logs","Database Backup")),
    STAFF("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Receipts","Suppliers","Reorder","Shelf map","Bundles")),
    /** Compatibility constants for older source references; stored legacy values normalize to STAFF. */
    @Deprecated PHARMACIST("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reorder","Shelf map","Bundles")),
    @Deprecated CASHIER("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reorder","Shelf map","Bundles"));
    private final String label, home;
    private final Set<String> screens;
    // Creates role with the supplied values and prepares its required state.
    Role(String label,String home,Set<String> screens){this.label=label;this.home=home;this.screens=screens;}

    // Returns the current label value.
    public String getLabel(){return label;}

    // Returns the current home screen value.
    public String getHomeScreen(){return home;}

    // Returns whether can open is true.
    public boolean canOpen(String screen){return screens.contains(screen);}

    // Returns whether is admin is true.
    public boolean isAdmin(){return this==ADMIN;}

    // Handles the all roles operation for this class.
    public static List<Role> allRoles(){return List.of(ADMIN,STAFF);}

    // Handles the staff roles operation for this class.
    public static List<Role> staffRoles(){return List.of(STAFF);}
    /** Old Pharmacist/Cashier accounts are treated as Staff, never as Admin. */

    public static Role fromDb(String value){return "ADMIN".equalsIgnoreCase(value==null?"":value.trim())?ADMIN:STAFF;}
    @Override public String toString(){return label;}
}