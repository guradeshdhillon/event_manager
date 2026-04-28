package com.svcet.campus.repository;

import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;

import java.util.List;

/**
 * Handles all check-in logic for the Organizer.
 *
 * Supports two check-in modes:
 * 1. QR Scan: parse QR content → extract rollNo + eventId → mark attended
 * 2. Manual:  organizer types roll number → find student → mark attended
 *
 * Both modes resolve to the same core markAttended() method.
 *
 * OOP Concepts:
 * - Encapsulation: all check-in rules in one class
 * - Exception Handling: FileStorageException propagated to caller
 * - Inheritance: User downcast to Student to access rollNo
 * - File Handling: registration record updated in registrations.json
 * - Classes & Objects: CheckInResult inner class for structured return
 */
public class CheckInManager {

    private final DataManager dataManager;

    /**
     * Constructor — receives DataManager as dependency.
     * OOP Concept: Constructor, Dependency pattern
     */
    public CheckInManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Result class — structured return from check-in attempts
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Encapsulates the result of a check-in attempt.
     *
     * OOP Concept: Inner class, Encapsulation
     * Instead of using boolean + Toast in the manager (which would
     * couple business logic to Android UI), we return a result object
     * that the Fragment uses to decide what to show.
     */
    public static class CheckInResult {

        public enum Status {
            SUCCESS,            // check-in marked successfully
            ALREADY_CHECKED_IN, // student already marked as attended
            NOT_REGISTERED,     // student not registered for this event
            STUDENT_NOT_FOUND,  // roll number doesn't match any user
            INVALID_QR,         // QR content format is wrong
            SAVE_FAILED         // FileStorageException during save
        }

        private final Status  status;
        private final String  message;
        private final String  studentName;
        private final String  rollNo;

        /**
         * Parameterized constructor for CheckInResult.
         * OOP Concept: Constructor
         */
        public CheckInResult(Status status, String message,
                             String studentName, String rollNo) {
            this.status      = status;
            this.message     = message;
            this.studentName = studentName;
            this.rollNo      = rollNo;
        }

        /** Convenience constructor for error results (no student info). */
        public CheckInResult(Status status, String message) {
            this(status, message, "", "");
        }

        public Status getStatus()      { return status; }
        public String getMessage()     { return message; }
        public String getStudentName() { return studentName; }
        public String getRollNo()      { return rollNo; }

        /** Returns true only when check-in was newly marked. */
        public boolean isSuccess() {
            return status == Status.SUCCESS;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // QR-based Check-in
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Processes a scanned QR code string and performs check-in.
     *
     * Expected QR format: "SVCET_CHECKIN:{rollNo}:{eventId}"
     *
     * OOP Concept: Exception Handling — all failure paths return
     *              CheckInResult with appropriate status instead of throwing,
     *              keeping the Fragment code clean
     *
     * @param scannedContent raw string from ZXing QR scanner
     * @param expectedEventId the event currently being managed
     * @return CheckInResult with success/failure details
     */
    public CheckInResult processQRCheckIn(String scannedContent,
                                          String expectedEventId) {

        // ── Step 1: Validate QR format ────────────────────────────────
        if (scannedContent == null || scannedContent.isEmpty()) {
            return new CheckInResult(
                    CheckInResult.Status.INVALID_QR,
                    "Empty QR code scanned.");
        }

        if (!scannedContent.startsWith("SVCET_CHECKIN:")) {
            return new CheckInResult(
                    CheckInResult.Status.INVALID_QR,
                    "Invalid QR format. Not a SVCET check-in code.");
        }

        // Parse: "SVCET_CHECKIN:{rollNo}:{eventId}"
        String payload = scannedContent.replace("SVCET_CHECKIN:", "");
        String[] parts = payload.split(":");

        if (parts.length != 2) {
            return new CheckInResult(
                    CheckInResult.Status.INVALID_QR,
                    "QR code data is corrupted or incomplete.");
        }

        String rollNo  = parts[0].trim();
        String eventId = parts[1].trim();

        // ── Step 2: Verify the QR is for THIS event ────────────────────
        if (!expectedEventId.equals(eventId)) {
            return new CheckInResult(
                    CheckInResult.Status.INVALID_QR,
                    "This QR code is for a different event.");
        }

        // ── Step 3: Delegate to common check-in logic ──────────────────
        return markAttendedByRollNo(rollNo, eventId);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Manual Check-in
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Performs check-in for a student identified by roll number.
     * Called directly for manual check-in (organizer types roll number).
     *
     * @param rollNo  the student's roll number entered by organizer
     * @param eventId the event being attended
     * @return CheckInResult with success/failure details
     */
    public CheckInResult processManualCheckIn(String rollNo,
                                              String eventId) {
        if (rollNo == null || rollNo.trim().isEmpty()) {
            return new CheckInResult(
                    CheckInResult.Status.STUDENT_NOT_FOUND,
                    "Roll number cannot be empty.");
        }
        return markAttendedByRollNo(rollNo.trim().toUpperCase(), eventId);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Core Check-in Logic
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Core check-in method — finds student by roll number,
     * then marks their registration as attended.
     *
     * Called by both QR and manual check-in paths.
     *
     * OOP Concepts:
     * - Inheritance: iterates Users, downcasts to Student to check rollNo
     * - Exception Handling: FileStorageException caught,
     *   returns SAVE_FAILED result instead of crashing
     * - File Handling: registration updated in registrations.json
     *
     * @param rollNo  the student's roll number
     * @param eventId the event ID
     * @return CheckInResult indicating outcome
     */
    private CheckInResult markAttendedByRollNo(String rollNo,
                                               String eventId) {

        // ── Step 1: Find student by roll number ───────────────────────
        // OOP Concept: Inheritance — iterating User list, casting to Student
        Student targetStudent = null;
        List<User> allUsers   = dataManager.getAllUsers();

        for (User user : allUsers) {
            // Only Student subclass has getRollNo()
            // OOP Concept: instanceof check + safe downcast (Inheritance)
            if (user instanceof Student) {
                Student s = (Student) user;
                if (s.getRollNo().equalsIgnoreCase(rollNo)) {
                    targetStudent = s;
                    break;
                }
            }
        }

        if (targetStudent == null) {
            return new CheckInResult(
                    CheckInResult.Status.STUDENT_NOT_FOUND,
                    "No student found with roll number: " + rollNo);
        }

        // ── Step 2: Find their registration for this event ────────────
        List<Registration> registrations = dataManager.getAllRegistrations();
        Registration targetRegistration  = null;

        for (Registration reg : registrations) {
            if (reg.getStudentId().equals(targetStudent.getId())
                    && reg.getEventId().equals(eventId)) {
                targetRegistration = reg;
                break;
            }
        }

        if (targetRegistration == null) {
            return new CheckInResult(
                    CheckInResult.Status.NOT_REGISTERED,
                    rollNo + " is not registered for this event.",
                    targetStudent.getName(),
                    rollNo);
        }

        // ── Step 3: Check if already marked attended ───────────────────
        if (targetRegistration.isAttended()) {
            return new CheckInResult(
                    CheckInResult.Status.ALREADY_CHECKED_IN,
                    rollNo + " is already checked in.",
                    targetStudent.getName(),
                    rollNo);
        }

        // ── Step 4: Mark as attended and save ─────────────────────────
        // OOP Concept: File Handling — updates registrations.json
        targetRegistration.setAttended(true);

        try {
            dataManager.updateRegistration(targetRegistration);

            return new CheckInResult(
                    CheckInResult.Status.SUCCESS,
                    "✅ " + targetStudent.getName()
                            + " (" + rollNo + ") checked in!",
                    targetStudent.getName(),
                    rollNo);

        } catch (FileStorageException e) {
            // Undo the in-memory change since disk save failed
            targetRegistration.setAttended(false);
            return new CheckInResult(
                    CheckInResult.Status.SAVE_FAILED,
                    "Check-in failed to save: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Statistics helper
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Returns the count of students who have been marked as attended
     * for a specific event.
     *
     * @param eventId the event ID to count attendance for
     * @return number of attended registrations
     */
    public int getAttendanceCount(String eventId) {
        int count = 0;
        for (Registration r : dataManager.getAllRegistrations()) {
            if (r.getEventId().equals(eventId) && r.isAttended()) {
                count++;
            }
        }
        return count;
    }
}