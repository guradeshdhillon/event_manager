package com.svcet.campus.exceptions;

/**
 * CHECKED exception — thrown when an organizer tries to create
 * an event with invalid dates (e.g., end date before start date,
 * event in the past).
 *
 * CHECKED because organizer explicitly inputs dates and the
 * system MUST force them to handle this at compile time.
 *
 * OOP Concept: Custom Checked Exception, Inheritance (extends Exception)
 */
public class InvalidEventDateException extends Exception {

    private final String reason;

    /** Default constructor */
    public InvalidEventDateException() {
        super("The event dates are invalid.");
        this.reason = "Unknown reason";
    }

    /** Parameterized constructor with specific reason */
    public InvalidEventDateException(String reason) {
        super("Invalid event date: " + reason);
        this.reason = reason;
    }

    /** Copy constructor — demonstrates copy constructor concept */
    public InvalidEventDateException(InvalidEventDateException other) {
        super(other.getMessage());
        this.reason = other.reason;
    }

    public String getReason() { return reason; }
}