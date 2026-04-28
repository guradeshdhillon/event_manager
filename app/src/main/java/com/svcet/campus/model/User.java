package com.svcet.campus.model;

/**
 * Abstract base class for all app users.
 *
 * OOP Concepts: Abstract Class, Encapsulation,
 *               Constructors (default, parameterized, copy)
 */
public abstract class User {

    public static final String ROLE_STUDENT   = "STUDENT";
    public static final String ROLE_ORGANIZER = "ORGANIZER";

    private String id;
    private String name;
    private String email;
    private String password; // stored as plain text (academic scope only)
    private String role;     // "STUDENT" or "ORGANIZER"

    // Default Constructor
    public User() {
        this.id       = "";
        this.name     = "";
        this.email    = "";
        this.password = "";
        this.role     = "";
    }

    // Parameterized Constructor
    public User(String id, String name, String email,
                String password, String role) {
        this.id       = id;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    // Copy Constructor
    public User(User other) {
        this.id       = other.id;
        this.name     = other.name;
        this.email    = other.email;
        this.password = other.password;
        this.role     = other.role;
    }

    /**
     * Abstract: each subclass must provide its display label.
     */
    public abstract String getRoleDisplayName();

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getId()                   { return id; }
    public void setId(String id)            { this.id = id; }

    public String getName()                 { return name; }
    public void setName(String name)        { this.name = name; }

    public String getEmail()                { return email; }
    public void setEmail(String email)      { this.email = email; }

    public String getPassword()             { return password; }
    public void setPassword(String pass)    { this.password = pass; }

    public String getRole()                 { return role; }
    public void setRole(String role)        { this.role = role; }

    @Override
    public String toString() {
        return "[" + role + "] " + name + " <" + email + ">";
    }
}