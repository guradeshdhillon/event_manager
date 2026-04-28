/*
 * ═══════════════════════════════════════════════════════════════
 *  OOP CONCEPTS DEMONSTRATED — QUICK REFERENCE FOR EVALUATOR
 * ═══════════════════════════════════════════════════════════════
 *
 *  1. CLASSES & OBJECTS
 *     Event, User, Registration, Feedback, CheckInManager,
 *     RegistrationManager, DataManager, ReportGenerator, QRUtils
 *
 *  2. CONSTRUCTORS
 *     Every model class has:
 *     - Default constructor (used by Gson deserialization)
 *     - Parameterized constructor (used when creating new objects)
 *     - Copy constructor (used when editing/cloning)
 *     See: Event.java, Student.java, HackathonEvent.java, Feedback.java
 *
 *  3. INHERITANCE
 *     Event  → HackathonEvent, WorkshopEvent, GuestLectureEvent
 *     User   → Student, Organizer
 *     All exceptions extend RuntimeException or Exception
 *     See: model/ package
 *
 *  4. POLYMORPHISM (Runtime)
 *     event.getEventType()         → different string per subclass
 *     event.getTypeSpecificInfo()  → different info per subclass
 *     event.validateEvent()        → different rules per subclass
 *     user.getRoleDisplayName()    → different per Student/Organizer
 *     EventAdapter binds all Event subtypes via single List<Event>
 *     See: EventAdapter.java, EventDetailFragment.java,
 *          EventManagementFragment.java
 *
 *  5. ABSTRACT CLASSES
 *     Event  — abstract, defines contract for all event types
 *     User   — abstract, defines contract for all user roles
 *     See: Event.java, User.java
 *
 *  6. INTERFACES
 *     Registrable — registerStudent(), cancelRegistration(),
 *                   isRegistrationOpen()
 *     Implemented by: Event.java
 *     Used by: RegistrationManager.java
 *     EventAdapter.OnEventClickListener — callback interface
 *     MyEventsAdapter.OnMyEventActionListener — callback interface
 *
 *  7. EXCEPTION HANDLING
 *     Custom checked:   InvalidEventDateException, FileStorageException
 *     Custom unchecked: EventFullException, AlreadyRegisteredException,
 *                       RegistrationDeadlinePassedException
 *     try-catch-finally in every DataManager read/write method
 *     See: DataManager.java, RegistrationManager.java,
 *          EventDetailFragment.java, ReportGenerator.java
 *
 *  8. FILE HANDLING
 *     BufferedReader + FileReader  → reads JSON from internal storage
 *     BufferedWriter + FileWriter  → writes JSON to internal storage
 *     Files: all_events.json, users.json, registrations.json,
 *            feedback.json, current_user.json
 *     Reports: {EventTitle}_report.txt, {EventTitle}_report.csv
 *     See: DataManager.java, ReportGenerator.java
 *
 *  9. PACKAGES
 *     com.svcet.campus.model       — data models
 *     com.svcet.campus.exceptions  — custom exceptions
 *     com.svcet.campus.repository  — file I/O layer
 *     com.svcet.campus.utils       — helper utilities
 *     com.svcet.campus.ui.activities — Activity classes
 *     com.svcet.campus.ui.fragments  — Fragment screens
 * ═══════════════════════════════════════════════════════════════
 */

package com.svcet.campus.model;

import com.svcet.campus.exceptions.AlreadyRegisteredException;
import com.svcet.campus.exceptions.EventFullException;
import com.svcet.campus.exceptions.InvalidEventDateException;
import com.svcet.campus.exceptions.RegistrationDeadlinePassedException;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * ABSTRACT base class for all campus tech events.
 *
 * Cannot be instantiated directly — you must create a
 * HackathonEvent, WorkshopEvent, or GuestLectureEvent.
 *
 * Implements Registrable interface, providing common
 * registration logic while leaving type-specific behavior
 * to subclasses via abstract methods.
 *
 * OOP Concepts Demonstrated:
 * - Abstract Class
 * - Interface Implementation (Registrable)
 * - Encapsulation (private fields + getters/setters)
 * - Constructors (default + parameterized + copy)
 * - Polymorphism (abstract methods overridden in subclasses)
 */
public abstract class Event implements Registrable {

    // ── Status constants ───────────────────────────────────────────────────────
    public static final String STATUS_UPCOMING  = "UPCOMING";
    public static final String STATUS_ONGOING   = "ONGOING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // ── IST Timezone used for all date operations ──────────────────────────────
    public static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    // ── Formatter for displaying dates in UI ──────────────────────────────────
    public static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // ─────────────────────────────────────────────────────────────────────────
    // Fields (private — accessed only via getters/setters)
    // ─────────────────────────────────────────────────────────────────────────

    private String id;
    private String title;
    private String description;
    private ZonedDateTime startDateTime;
    private ZonedDateTime endDateTime;
    private String venue;
    private int maxCapacity;
    private int currentRegistrations;
    private String department;
    private String status;
    private String organizerId;

    // ─────────────────────────────────────────────────────────────────────────
    // Constructor 1: Default Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Default constructor — sets safe initial values.
     * Used by Gson during deserialization.
     *
     * OOP Concept: Default Constructor
     */
    public Event() {
        this.id                   = "";
        this.title                = "";
        this.description          = "";
        this.venue                = "";
        this.maxCapacity          = 50;   // default capacity
        this.currentRegistrations = 0;
        this.department           = "";
        this.status               = STATUS_UPCOMING;
        this.organizerId          = "";
        this.startDateTime        = ZonedDateTime.now(IST);
        this.endDateTime          = ZonedDateTime.now(IST).plusHours(2);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Constructor 2: Parameterized Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parameterized constructor — used when creating a new event.
     *
     * OOP Concept: Parameterized Constructor
     *
     * @param id            unique event ID (UUID)
     * @param title         event title
     * @param description   event description
     * @param startDateTime event start (IST)
     * @param endDateTime   event end (IST)
     * @param venue         venue name
     * @param maxCapacity   maximum number of registrations allowed
     * @param department    organizing department
     * @param organizerId   ID of the organizer user
     * @throws InvalidEventDateException if dates are logically invalid
     */
    public Event(String id,
                 String title,
                 String description,
                 ZonedDateTime startDateTime,
                 ZonedDateTime endDateTime,
                 String venue,
                 int maxCapacity,
                 String department,
                 String organizerId) throws InvalidEventDateException {

        // Validate dates before assigning
        if (startDateTime == null || endDateTime == null) {
            throw new InvalidEventDateException("Start and end dates cannot be null.");
        }
        if (!endDateTime.isAfter(startDateTime)) {
            throw new InvalidEventDateException(
                    "End date must be after start date.");
        }
        if (startDateTime.isBefore(ZonedDateTime.now(IST))) {
            throw new InvalidEventDateException(
                    "Event cannot be scheduled in the past.");
        }

        this.id                   = id;
        this.title                = title;
        this.description          = description;
        this.startDateTime        = startDateTime;
        this.endDateTime          = endDateTime;
        this.venue                = venue;
        this.maxCapacity          = maxCapacity;
        this.currentRegistrations = 0;
        this.department           = department;
        this.status               = STATUS_UPCOMING;
        this.organizerId          = organizerId;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Constructor 3: Copy Constructor
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Copy constructor — creates a deep copy of an existing event.
     * Useful when editing events (work on a copy, discard if cancelled).
     *
     * OOP Concept: Copy Constructor
     *
     * @param other the Event to copy from
     */
    public Event(Event other) {
        this.id                   = other.id;
        this.title                = other.title;
        this.description          = other.description;
        this.startDateTime        = other.startDateTime;
        this.endDateTime          = other.endDateTime;
        this.venue                = other.venue;
        this.maxCapacity          = other.maxCapacity;
        this.currentRegistrations = other.currentRegistrations;
        this.department           = other.department;
        this.status               = other.status;
        this.organizerId          = other.organizerId;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Abstract Methods — MUST be overridden by each subclass
    // This is where POLYMORPHISM lives
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns a formatted string of type-specific details.
     * e.g., HackathonEvent returns team size + prize info.
     *
     * OOP Concept: Abstract Method, Polymorphism
     */
    public abstract String getTypeSpecificInfo();

    /**
     * Validates type-specific rules for this event.
     * e.g., WorkshopEvent checks durationHours > 0.
     *
     * OOP Concept: Abstract Method, Polymorphism
     */
    public abstract boolean validateEvent();

    /**
     * Returns the type label for this event.
     * e.g., "Hackathon", "Workshop", "Guest Lecture"
     *
     * OOP Concept: Abstract Method, Polymorphism
     */
    public abstract String getEventType();

    // ─────────────────────────────────────────────────────────────────────────
    // Registrable Interface — Concrete Implementation
    // (Common logic shared by ALL event types)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Checks if registration is currently open.
     * Registration is open if:
     * - Event status is UPCOMING
     * - Current registrations < max capacity
     *
     * OOP Concept: Interface method implementation
     */
    @Override
    public boolean isRegistrationOpen() {
        return STATUS_UPCOMING.equals(this.status)
                && this.currentRegistrations < this.maxCapacity;
    }

    /**
     * Registers a student — increments currentRegistrations.
     * Validation (capacity, deadline, duplicate) is handled
     * by the Repository layer before calling this method.
     *
     * OOP Concept: Interface method implementation
     */
    @Override
    public boolean registerStudent(String studentId)
            throws EventFullException,
            AlreadyRegisteredException,
            RegistrationDeadlinePassedException {

        // Guard: check capacity
        if (currentRegistrations >= maxCapacity) {
            throw new EventFullException(maxCapacity);
        }
        // Guard: check if event has already started
        if (!STATUS_UPCOMING.equals(status)) {
            throw new RegistrationDeadlinePassedException(title);
        }

        currentRegistrations++;
        return true;
    }

    /**
     * Cancels a student's registration — decrements currentRegistrations.
     * Returns false if no registrations exist to cancel.
     *
     * OOP Concept: Interface method implementation
     */
    @Override
    public boolean cancelRegistration(String studentId) {
        if (currentRegistrations > 0) {
            currentRegistrations--;
            return true;
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helper Methods
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns start date as a formatted display string in IST.
     */
    public String getFormattedStartDate() {
        return startDateTime != null
                ? startDateTime.format(DISPLAY_FORMATTER)
                : "Date not set";
    }

    /**
     * Returns end date as a formatted display string in IST.
     */
    public String getFormattedEndDate() {
        return endDateTime != null
                ? endDateTime.format(DISPLAY_FORMATTER)
                : "Date not set";
    }

    /**
     * Returns remaining seats available.
     */
    public int getRemainingSeats() {
        return maxCapacity - currentRegistrations;
    }

    /**
     * Updates event status based on current IST time.
     * Call this before displaying any event.
     */
    public void refreshStatus() {
        ZonedDateTime now = ZonedDateTime.now(IST);
        if (STATUS_CANCELLED.equals(status)) return; // never auto-change cancelled

        if (now.isBefore(startDateTime)) {
            this.status = STATUS_UPCOMING;
        } else if (now.isAfter(endDateTime)) {
            this.status = STATUS_COMPLETED;
        } else {
            this.status = STATUS_ONGOING;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Getters and Setters
    // ─────────────────────────────────────────────────────────────────────────

    public String getId()                         { return id; }
    public void setId(String id)                  { this.id = id; }

    public String getTitle()                      { return title; }
    public void setTitle(String title)            { this.title = title; }

    public String getDescription()                { return description; }
    public void setDescription(String desc)       { this.description = desc; }

    public ZonedDateTime getStartDateTime()       { return startDateTime; }
    public void setStartDateTime(ZonedDateTime d) { this.startDateTime = d; }

    public ZonedDateTime getEndDateTime()         { return endDateTime; }
    public void setEndDateTime(ZonedDateTime d)   { this.endDateTime = d; }

    public String getVenue()                      { return venue; }
    public void setVenue(String venue)            { this.venue = venue; }

    public int getMaxCapacity()                   { return maxCapacity; }
    public void setMaxCapacity(int cap)           { this.maxCapacity = cap; }

    public int getCurrentRegistrations()          { return currentRegistrations; }
    public void setCurrentRegistrations(int n)    { this.currentRegistrations = n; }

    public String getDepartment()                 { return department; }
    public void setDepartment(String dept)        { this.department = dept; }

    public String getStatus()                     { return status; }
    public void setStatus(String status)          { this.status = status; }

    public String getOrganizerId()                { return organizerId; }
    public void setOrganizerId(String id)         { this.organizerId = id; }

    /**
     * toString() — useful for logging and debugging.
     */
    @Override
    public String toString() {
        return "[" + getEventType() + "] " + title
                + " | " + department
                + " | " + status
                + " | " + getFormattedStartDate();
    }
}