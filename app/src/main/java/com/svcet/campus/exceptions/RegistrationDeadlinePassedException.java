package com.svcet.campus.exceptions;

/**
 * Thrown when a student tries to register after the event
 * has already started or its registration deadline has passed.
 *
 * UNCHECKED exception.
 *
 * OOP Concept: Custom Exception, Inheritance
 */
public class RegistrationDeadlinePassedException extends RuntimeException {

    private final String eventTitle;

    /** Default constructor */
    public RegistrationDeadlinePassedException() {
        super("Registration deadline has passed for this event.");
        this.eventTitle = "";
    }

    /** Parameterized constructor */
    public RegistrationDeadlinePassedException(String eventTitle) {
        super("Registration deadline has passed for: " + eventTitle);
        this.eventTitle = eventTitle;
    }

    public String getEventTitle() { return eventTitle; }
}