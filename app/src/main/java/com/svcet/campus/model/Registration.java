package com.svcet.campus.model;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a student's registration for an event.
 *
 * OOP Concepts: Class, Object, Encapsulation, Constructors
 */
public class Registration {

    private String id;               // unique registration ID
    private String studentId;
    private String eventId;
    private ZonedDateTime registrationDate;
    private boolean attended;        // marked true after check-in

    // Default Constructor
    public Registration() {
        this.id               = "";
        this.studentId        = "";
        this.eventId          = "";
        this.registrationDate = ZonedDateTime.now(Event.IST);
        this.attended         = false;
    }

    // Parameterized Constructor
    public Registration(String id, String studentId,
                        String eventId, ZonedDateTime registrationDate) {
        this.id               = id;
        this.studentId        = studentId;
        this.eventId          = eventId;
        this.registrationDate = registrationDate;
        this.attended         = false;
    }

    // Copy Constructor
    public Registration(Registration other) {
        this.id               = other.id;
        this.studentId        = other.studentId;
        this.eventId          = other.eventId;
        this.registrationDate = other.registrationDate;
        this.attended         = other.attended;
    }

    public String getFormattedDate() {
        return registrationDate != null
                ? registrationDate.format(
                DateTimeFormatter.ofPattern("dd MMM yyyy"))
                : "Unknown";
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getId()                            { return id; }
    public void setId(String id)                     { this.id = id; }

    public String getStudentId()                     { return studentId; }
    public void setStudentId(String studentId)       { this.studentId = studentId; }

    public String getEventId()                       { return eventId; }
    public void setEventId(String eventId)           { this.eventId = eventId; }

    public ZonedDateTime getRegistrationDate()       { return registrationDate; }
    public void setRegistrationDate(ZonedDateTime d) { this.registrationDate = d; }

    public boolean isAttended()                      { return attended; }
    public void setAttended(boolean attended)        { this.attended = attended; }
}