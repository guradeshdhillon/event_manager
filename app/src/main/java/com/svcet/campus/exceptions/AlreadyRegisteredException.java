package com.svcet.campus.exceptions;

/**
 * Thrown when a student attempts to register for an event
 * they have already registered for.
 *
 * UNCHECKED exception — this is a logic guard,
 * UI should prevent this from happening in the first place.
 *
 * OOP Concept: Custom Exception, Inheritance
 */
public class AlreadyRegisteredException extends RuntimeException {

    private final String studentId;
    private final String eventId;

    /** Default constructor */
    public AlreadyRegisteredException() {
        super("Student is already registered for this event.");
        this.studentId = "";
        this.eventId = "";
    }

    /** Parameterized constructor with context info */
    public AlreadyRegisteredException(String studentId, String eventId) {
        super("Student [" + studentId + "] is already registered for event [" + eventId + "].");
        this.studentId = studentId;
        this.eventId = eventId;
    }

    public String getStudentId() { return studentId; }
    public String getEventId()   { return eventId; }
}