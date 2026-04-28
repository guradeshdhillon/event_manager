package com.svcet.campus.model;

import com.svcet.campus.exceptions.InvalidEventDateException;
import java.time.ZonedDateTime;

/**
 * Concrete subclass of Event for Hackathon-type events.
 *
 * Adds hackathon-specific fields: teamSize and prizeDetails.
 * Overrides all three abstract methods — demonstrating POLYMORPHISM.
 *
 * OOP Concepts: Inheritance, Polymorphism (method overriding),
 *               Constructors (default, parameterized, copy)
 */
public class HackathonEvent extends Event {

    // ── Hackathon-specific fields ──────────────────────────────────────────
    private int teamSize;       // number of members per team
    private String prizeDetails; // e.g., "1st: ₹10,000 | 2nd: ₹5,000"

    // ─────────────────────────────────────────────────────────────────────────
    // Default Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Default constructor — calls super() then sets hackathon defaults.
     * Required by Gson for deserialization.
     */
    public HackathonEvent() {
        super(); // calls Event's default constructor
        this.teamSize    = 2;
        this.prizeDetails = "";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Parameterized Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Full parameterized constructor.
     * Calls super() with common fields, then adds hackathon-specific ones.
     */
    public HackathonEvent(String id,
                          String title,
                          String description,
                          ZonedDateTime startDateTime,
                          ZonedDateTime endDateTime,
                          String venue,
                          int maxCapacity,
                          String department,
                          String organizerId,
                          int teamSize,
                          String prizeDetails) throws InvalidEventDateException {

        // Call parent parameterized constructor (validates dates)
        super(id, title, description, startDateTime, endDateTime,
                venue, maxCapacity, department, organizerId);

        this.teamSize    = teamSize;
        this.prizeDetails = prizeDetails;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Copy Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Copy constructor — deep copies both parent and child fields.
     *
     * @param other the HackathonEvent to copy
     */
    public HackathonEvent(HackathonEvent other) {
        super(other); // copies all Event fields
        this.teamSize    = other.teamSize;
        this.prizeDetails = other.prizeDetails;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Abstract Method Overrides — POLYMORPHISM
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns hackathon-specific info for display.
     * This is RUNTIME POLYMORPHISM — the exact method called
     * depends on the actual object type at runtime.
     */
    @Override
    public String getTypeSpecificInfo() {
        return "Team Size: " + teamSize + " members\n"
                + "Prizes: " + (prizeDetails.isEmpty() ? "TBD" : prizeDetails);
    }

    /**
     * Validates hackathon-specific rules.
     */
    @Override
    public boolean validateEvent() {
        return teamSize >= 1
                && teamSize <= 10
                && getTitle() != null
                && !getTitle().trim().isEmpty()
                && getMaxCapacity() > 0;
    }

    /**
     * Returns the event type label.
     */
    @Override
    public String getEventType() {
        return "Hackathon";
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public int getTeamSize()                      { return teamSize; }
    public void setTeamSize(int teamSize)         { this.teamSize = teamSize; }

    public String getPrizeDetails()               { return prizeDetails; }
    public void setPrizeDetails(String prize)     { this.prizeDetails = prize; }
}