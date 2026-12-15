package model;

/** A company that delivers stock. */
public class Supplier {

    private int id;
    private String name;
    private String contactPerson;
    private String phone;
    private String address;

    public Supplier(int id, String name, String contactPerson, String phone, String address) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.address = address;
    }

    // Retrieves code for the current operation.
    public String getCode() {
        return String.format("S%03d", id);
    }

    // Retrieves id for the current operation.
    public int getId() { return id; }
    // Retrieves name for the current operation.
    public String getName() { return name; }
    // Retrieves contact person for the current operation.
    public String getContactPerson() { return contactPerson; }
    // Retrieves phone for the current operation.
    public String getPhone() { return phone; }
    // Retrieves address for the current operation.
    public String getAddress() { return address; }

    @Override
    // Performs to string as part of this class's responsibility.
    public String toString() {
        return name;
    }
}
