package com.svcet.campus.model;

import com.svcet.campus.exceptions.InvalidEventDateException;
import java.time.ZonedDateTime;

/**
 * Concrete subclass of Event for Workshop-type events.
 *
 * Adds: prerequisites (comma-separated) and durationHours.
 *
 * OOP Concepts: Inheritance, Polymorphism, Constructors
 */
public class WorkshopEvent extends Event {

    private String prerequisites; // e.g., "Basic Python, Git knowledge"
    private float durationHours;  // e.g., 3.5 hours

    // Default Constructor
    public WorkshopEvent() {
        super();
        this.prerequisites = "None";
        this.durationHours = 1.0f;
    }

    // Parameterized Constructor
    public WorkshopEvent(String id,
                         String title,
                         String description,
                         ZonedDateTime startDateTime,
                         ZonedDateTime endDateTime,
                         String venue,
                         int maxCapacity,
                         String department,
                         String organizerId,
                         String prerequisites,
                         float durationHours) throws InvalidEventDateException {

        super(id, title, description, startDateTime, endDateTime,
                venue, maxCapacity, department, organizerId);

        this.prerequisites = prerequisites;
        this.durationHours = durationHours;
    }

    // Copy Constructor
    public WorkshopEvent(WorkshopEvent other) {
        super(other);
        this.prerequisites = other.prerequisites;
        this.durationHours = other.durationHours;
    }

    // ── Abstract Method Overrides ──────────────────────────────────────────

    @Override
    public String getTypeSpecificInfo() {
        return "Duration: " + durationHours + " hours\n"
                + "Prerequisites: " + prerequisites;
    }

    @Override
    public boolean validateEvent() {
        return durationHours > 0
                && durationHours <= 24
                && getTitle() != null
                && !getTitle().trim().isEmpty()
                && getMaxCapacity() > 0;
    }

    @Override
    public String getEventType() {
        return "Workshop";
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getPrerequisites()               { return prerequisites; }
    public void setPrerequisites(String prereqs)   { this.prerequisites = prereqs; }

    public float getDurationHours()                { return durationHours; }
    public void setDurationHours(float hours)      { this.durationHours = hours; }
}