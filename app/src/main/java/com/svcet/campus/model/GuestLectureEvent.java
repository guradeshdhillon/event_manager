package com.svcet.campus.model;

import com.svcet.campus.exceptions.InvalidEventDateException;
import java.time.ZonedDateTime;

/**
 * Concrete subclass of Event for Guest Lecture-type events.
 *
 * Adds: speakerName and speakerBio.
 *
 * OOP Concepts: Inheritance, Polymorphism, Constructors
 */
public class GuestLectureEvent extends Event {

    private String speakerName;
    private String speakerBio;

    // Default Constructor
    public GuestLectureEvent() {
        super();
        this.speakerName = "";
        this.speakerBio  = "";
    }

    // Parameterized Constructor
    public GuestLectureEvent(String id,
                             String title,
                             String description,
                             ZonedDateTime startDateTime,
                             ZonedDateTime endDateTime,
                             String venue,
                             int maxCapacity,
                             String department,
                             String organizerId,
                             String speakerName,
                             String speakerBio) throws InvalidEventDateException {

        super(id, title, description, startDateTime, endDateTime,
                venue, maxCapacity, department, organizerId);

        this.speakerName = speakerName;
        this.speakerBio  = speakerBio;
    }

    // Copy Constructor
    public GuestLectureEvent(GuestLectureEvent other) {
        super(other);
        this.speakerName = other.speakerName;
        this.speakerBio  = other.speakerBio;
    }

    // ── Abstract Method Overrides ──────────────────────────────────────────

    @Override
    public String getTypeSpecificInfo() {
        return "Speaker: " + speakerName + "\n"
                + "Bio: " + (speakerBio.isEmpty() ? "N/A" : speakerBio);
    }

    @Override
    public boolean validateEvent() {
        return speakerName != null
                && !speakerName.trim().isEmpty()
                && getTitle() != null
                && !getTitle().trim().isEmpty()
                && getMaxCapacity() > 0;
    }

    @Override
    public String getEventType() {
        return "Guest Lecture";
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getSpeakerName()                 { return speakerName; }
    public void setSpeakerName(String name)        { this.speakerName = name; }

    public String getSpeakerBio()                  { return speakerBio; }
    public void setSpeakerBio(String bio)          { this.speakerBio = bio; }
}