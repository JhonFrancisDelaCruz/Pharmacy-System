package model;

/** A company that delivers stock. */
public class Supplier {

    private int id;
    private String name;
    private String contactPerson;
    private String phone;
    private String address;

    // Creates supplier with the supplied values and prepares its required state.
    public Supplier(int id, String name, String contactPerson, String phone, String address) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.address = address;
    }

    // Returns the current code value.
    public String getCode() {
        return String.format("S%03d", id);
    }

    // Returns the current id value.
    public int getId() { return id; }

    // Returns the current name value.
    public String getName() { return name; }

    // Returns the current contact person value.
    public String getContactPerson() { return contactPerson; }

    // Returns the current phone value.
    public String getPhone() { return phone; }

    // Returns the current address value.
    public String getAddress() { return address; }

    @Override

    // Handles the to string operation for this class.
    public String toString() {
        return name;
    }
}
