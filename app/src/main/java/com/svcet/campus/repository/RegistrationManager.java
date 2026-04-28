package com.svcet.campus.repository;

import com.svcet.campus.exceptions.AlreadyRegisteredException;
import com.svcet.campus.exceptions.EventFullException;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.exceptions.RegistrationDeadlinePassedException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Registration;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Handles all registration business logic.
 *
 * Separates registration rules from the DataManager (which only does I/O).
 * This class enforces all constraints before writing anything to disk.
 *
 * OOP Concepts Demonstrated:
 * - Exception Handling: throws 3 different custom exceptions
 * - Interface (Registrable): calls event.registerStudent() which is
 *   the interface method implemented in the abstract Event class
 * - File Handling: delegates reads/writes to DataManager
 * - Encapsulation: all business rules in one place
 * - Polymorphism: works with any Event subtype via Event reference
 */
public class RegistrationManager {

    private final DataManager dataManager;

    /**
     * Constructor — receives DataManager as a dependency.
     *
     * OOP Concept: Constructor, Dependency injection pattern
     *
     * @param dataManager the singleton DataManager instance
     */
    public RegistrationManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /**
     * Registers a student for an event after checking all constraints.
     *
     * Constraint checks (in order):
     * 1. Event must exist
     * 2. Event must be UPCOMING (not started, completed, or cancelled)
     * 3. Student must not already be registered
     * 4. Event must have remaining capacity
     *
     * OOP Concepts:
     * - Exception Handling: throws checked + unchecked custom exceptions
     * - Interfaces: calls event.registerStudent() — the Registrable method
     * - Polymorphism: event parameter is any Event subtype
     * - File Handling: saves registration + updated event to JSON
     *
     * @param studentId the student's user ID
     * @param eventId   the target event's ID
     * @throws EventFullException                  if no seats remain
     * @throws AlreadyRegisteredException          if already registered
     * @throws RegistrationDeadlinePassedException if event has started/ended
     * @throws FileStorageException                if saving to disk fails
     */
    public Registration registerStudentForEvent(String studentId, String eventId)
            throws EventFullException,
            AlreadyRegisteredException,
            RegistrationDeadlinePassedException,
            FileStorageException {

        // ── Step 1: Load the event ─────────────────────────────────────
        Event event = dataManager.getEventById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        // ── Step 2: Refresh status based on current IST time ───────────
        event.refreshStatus();

        // ── Step 3: Check registration deadline ───────────────────────
        // Registration only allowed for UPCOMING events
        if (!Event.STATUS_UPCOMING.equals(event.getStatus())) {
            throw new RegistrationDeadlinePassedException(event.getTitle());
        }

        // ── Step 4: Check for duplicate registration ───────────────────
        if (dataManager.isStudentRegistered(studentId, eventId)) {
            throw new AlreadyRegisteredException(studentId, eventId);
        }

        // ── Step 5: Check capacity ────────────────────────────────────
        if (event.getCurrentRegistrations() >= event.getMaxCapacity()) {
            throw new EventFullException(event.getMaxCapacity());
        }

        // ── Step 6: Call registerStudent() via Registrable interface ───
        // This is an INTERFACE METHOD CALL on an abstract Event reference.
        // At runtime this calls Event's implementation of registerStudent()
        // which increments currentRegistrations.
        try {
            event.registerStudent(studentId);
        } catch (EventFullException | RegistrationDeadlinePassedException e) {
            // Re-throw — these were already checked above but Event's
            // implementation may have its own additional checks
            throw e;
        } catch (AlreadyRegisteredException e) {
            throw e;
        }

        // ── Step 7: Build Registration object ─────────────────────────
        Registration registration = new Registration(
                UUID.randomUUID().toString(),
                studentId,
                eventId,
                ZonedDateTime.now(Event.IST)
        );

        // ── Step 8: Persist both Registration and updated Event ────────
        // Order matters: save event first (with updated count),
        // then save registration record
        dataManager.saveEvent(event);          // updates currentRegistrations in JSON
        dataManager.saveRegistration(registration); // adds new registration record

        return registration;
    }

    /**
     * Cancels a student's registration for an event.
     *
     * Rules:
     * - Can only cancel if event is still UPCOMING
     * - Registration record must exist
     *
     * OOP Concept: Exception Handling, Interface (Registrable.cancelRegistration),
     *              File Handling (DataManager read/write)
     *
     * @param studentId the student's user ID
     * @param eventId   the target event's ID
     * @throws RegistrationDeadlinePassedException if event has already started
     * @throws FileStorageException                if saving fails
     * @throws IllegalArgumentException            if no registration found
     */
    // In RegistrationManager.java — replace cancelStudentRegistration():

    public void cancelStudentRegistration(String studentId, String eventId)
            throws RegistrationDeadlinePassedException, FileStorageException {

        Event event = dataManager.getEventById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        event.refreshStatus();

        if (!Event.STATUS_UPCOMING.equals(event.getStatus())) {
            throw new RegistrationDeadlinePassedException(event.getTitle());
        }

        if (!dataManager.isStudentRegistered(studentId, eventId)) {
            throw new IllegalArgumentException("No registration found to cancel.");
        }

        // Decrement count via interface method
        event.cancelRegistration(studentId);
        dataManager.saveEvent(event);

        // Remove registration record from the list and rewrite file
        java.util.List<Registration> allRegs = dataManager.getAllRegistrations();
        java.util.List<Registration> updated = new java.util.ArrayList<>();

        for (Registration r : allRegs) {
            // Keep all EXCEPT the one being cancelled
            if (!(r.getStudentId().equals(studentId)
                    && r.getEventId().equals(eventId))) {
                updated.add(r);
            }
        }

        // Clear cache and save the pruned list fresh
        dataManager.clearCache();
        for (Registration r : updated) {
            dataManager.saveRegistration(r);
        }
    }

    /**
     * Writes the updated registration list to disk.
     * Helper used by cancelStudentRegistration.
     *
     * This saves each registration individually to rebuild the file.
     * Simple but correct approach for academic scope.
     *
     * @param registrations the updated list to persist
     * @throws FileStorageException if write fails
     */
    private void writeUpdatedRegistrations(
            java.util.List<Registration> registrations)
            throws FileStorageException {

        // Clear cache and re-seed from our updated in-memory list
        // by saving each item (DataManager.saveRegistration adds to list,
        // so we need to clear first to avoid duplicates)
        dataManager.clearCache();

        // Write each registration fresh
        for (Registration r : registrations) {
            dataManager.saveRegistration(r);
        }
    }
}