package model;
import java.util.List;
import java.util.Set;
/** Application roles. Legacy database values are normalized by fromDb(). */
public enum Role {
    ADMIN("Admin","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reports","Reorder","Shelf map","Bundles","Settings","User Management","Audit Logs","Database Backup")),
    STAFF("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reorder","Shelf map","Bundles")),
    /** Compatibility constants for older source references; stored legacy values normalize to STAFF. */
    @Deprecated PHARMACIST("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reorder","Shelf map","Bundles")),
    @Deprecated CASHIER("Staff","Dashboard",Set.of("Dashboard","Medicines","Alerts","Sales","Suppliers","Reorder","Shelf map","Bundles"));
    private final String label, home;
    private final Set<String> screens;
    Role(String label,String home,Set<String> screens){this.label=label;this.home=home;this.screens=screens;}
    // Retrieves label for the current operation.
    public String getLabel(){return label;}
    // Retrieves home screen for the current operation.
    public String getHomeScreen(){return home;}
    // Checks can open and returns whether the condition is satisfied.
    public boolean canOpen(String screen){return screens.contains(screen);}
    // Checks is admin and returns whether the condition is satisfied.
    public boolean isAdmin(){return this==ADMIN;}
    // Performs all roles as part of this class's responsibility.
    public static List<Role> allRoles(){return List.of(ADMIN,STAFF);}
    // Performs staff roles as part of this class's responsibility.
    public static List<Role> staffRoles(){return List.of(STAFF);}
    /** Old Pharmacist/Cashier accounts are treated as Staff, never as Admin. */
    // Performs from db as part of this class's responsibility.
    public static Role fromDb(String value){return "ADMIN".equalsIgnoreCase(value==null?"":value.trim())?ADMIN:STAFF;}
    @Override public String toString(){return label;}
}