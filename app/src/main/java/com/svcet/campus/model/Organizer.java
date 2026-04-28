package com.svcet.campus.model;

/**
 * Concrete subclass of User representing an Event Organizer.
 *
 * OOP Concepts: Inheritance, Polymorphism, Constructors
 */
public class Organizer extends User {

    private String department;
    private String contactPhone;

    // Default Constructor
    public Organizer() {
        super();
        setRole(ROLE_ORGANIZER);
        this.department   = "";
        this.contactPhone = "";
    }

    // Parameterized Constructor
    public Organizer(String id, String name, String email,
                     String password, String department,
                     String contactPhone) {
        super(id, name, email, password, ROLE_ORGANIZER);
        this.department   = department;
        this.contactPhone = contactPhone;
    }

    // Copy Constructor
    public Organizer(Organizer other) {
        super(other);
        this.department   = other.department;
        this.contactPhone = other.contactPhone;
    }

    @Override
    public String getRoleDisplayName() {
        return "Organizer — " + department;
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getDepartment()                  { return department; }
    public void setDepartment(String dept)         { this.department = dept; }

    public String getContactPhone()                { return contactPhone; }
    public void setContactPhone(String phone)      { this.contactPhone = phone; }
}