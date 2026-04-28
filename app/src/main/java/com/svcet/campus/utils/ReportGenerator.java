package com.svcet.campus.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Feedback;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Generates attendance and event reports as TXT or CSV files.
 *
 * Reports are saved to the app's external files directory so the
 * organizer can access them via a file manager.
 *
 * OOP Concepts Demonstrated:
 * - File Handling: BufferedWriter + FileWriter write .txt and .csv files
 * - Exception Handling: IOException caught + wrapped in FileStorageException
 * - Polymorphism: event.getEventType() / getTypeSpecificInfo() used in report
 * - Encapsulation: all report logic in one utility class
 * - Packages: utils package, clean separation
 */
public class ReportGenerator {

    private static final String TAG = "ReportGenerator";

    // Private constructor — utility class, never instantiated
    private ReportGenerator() {}

    // ─────────────────────────────────────────────────────────────────────
    // TXT Report
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Generates a human-readable TXT attendance report for an event.
     *
     * Saved to: getExternalFilesDir()/Reports/{eventTitle}_report.txt
     *
     * OOP Concepts:
     * - File Handling: BufferedWriter + FileWriter
     * - Exception Handling: IOException caught, FileStorageException thrown
     * - Polymorphism: event.getEventType() + getTypeSpecificInfo()
     *
     * @param context     Android context for file path resolution
     * @param event       the event to report on
     * @param dataManager singleton DataManager for reading registrations
     * @return the generated File object
     * @throws FileStorageException if writing fails
     */
    public static File generateTxtReport(Context context,
                                         Event event,
                                         DataManager dataManager)
            throws FileStorageException {

        // Build report directory in external storage
        File reportsDir = new File(
                context.getExternalFilesDir(null), "Reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        // Sanitize event title for file name
        String safeTitle = event.getTitle()
                .replaceAll("[^a-zA-Z0-9_\\-]", "_");
        File reportFile = new File(reportsDir,
                safeTitle + "_report.txt");

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(reportFile));

            // ── Report Header ──────────────────────────────────────────
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("  CAMPUS TECH EVENT MANAGER — ATTENDANCE REPORT");
            writer.newLine();
            writer.write("  SVCET — St. Vincent Pallotti College");
            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.newLine();

            // ── Event Details ──────────────────────────────────────────
            writer.write("EVENT DETAILS");
            writer.newLine();
            writer.write("-".repeat(40));
            writer.newLine();
            writer.write("Title       : " + event.getTitle());
            writer.newLine();

            // POLYMORPHIC CALL — getEventType() dispatches to subclass
            writer.write("Type        : " + event.getEventType());
            writer.newLine();
            writer.write("Department  : " + event.getDepartment());
            writer.newLine();
            writer.write("Venue       : " + event.getVenue());
            writer.newLine();
            writer.write("Start       : "
                    + DateTimeUtils.formatFull(event.getStartDateTime()));
            writer.newLine();
            writer.write("End         : "
                    + DateTimeUtils.formatFull(event.getEndDateTime()));
            writer.newLine();
            writer.write("Status      : " + event.getStatus());
            writer.newLine();
            writer.write("Max Capacity: " + event.getMaxCapacity());
            writer.newLine();
            writer.newLine();

            // POLYMORPHIC CALL — getTypeSpecificInfo() per subclass
            writer.write("TYPE-SPECIFIC INFO");
            writer.newLine();
            writer.write("-".repeat(40));
            writer.newLine();
            writer.write(event.getTypeSpecificInfo());
            writer.newLine();
            writer.newLine();

            // ── Attendance Summary ─────────────────────────────────────
            List<Registration> registrations =
                    dataManager.getRegistrationsForEvent(event.getId());
            int totalRegistered = registrations.size();
            int totalAttended   = 0;
            for (Registration r : registrations) {
                if (r.isAttended()) totalAttended++;
            }

            writer.write("ATTENDANCE SUMMARY");
            writer.newLine();
            writer.write("-".repeat(40));
            writer.newLine();
            writer.write("Total Registered : " + totalRegistered);
            writer.newLine();
            writer.write("Total Attended   : " + totalAttended);
            writer.newLine();
            writer.write("Absent           : "
                    + (totalRegistered - totalAttended));
            writer.newLine();

            double attendancePct = totalRegistered > 0
                    ? (totalAttended * 100.0 / totalRegistered) : 0;
            writer.write(String.format(
                    "Attendance %%     : %.1f%%", attendancePct));
            writer.newLine();
            writer.newLine();

            // ── Feedback Summary ───────────────────────────────────────
            List<Feedback> feedbackList = dataManager.getAllFeedback();
            double totalRating = 0;
            int feedbackCount  = 0;
            for (Feedback f : feedbackList) {
                if (f.getEventId().equals(event.getId())) {
                    totalRating += f.getRating();
                    feedbackCount++;
                }
            }

            writer.write("FEEDBACK SUMMARY");
            writer.newLine();
            writer.write("-".repeat(40));
            writer.newLine();
            if (feedbackCount > 0) {
                writer.write("Responses    : " + feedbackCount);
                writer.newLine();
                writer.write(String.format(
                        "Avg. Rating  : %.1f / 5.0",
                        totalRating / feedbackCount));
                writer.newLine();
            } else {
                writer.write("No feedback received yet.");
                writer.newLine();
            }
            writer.newLine();

            // ── Student Attendance List ────────────────────────────────
            writer.write("STUDENT ATTENDANCE LIST");
            writer.newLine();
            writer.write("-".repeat(40));
            writer.newLine();
            writer.write(String.format(
                    "%-6s  %-20s  %-20s  %-12s  %s",
                    "No.", "Roll Number", "Name",
                    "Registered", "Attended?"));
            writer.newLine();
            writer.write("-".repeat(80));
            writer.newLine();

            int rowNum = 1;
            for (Registration reg : registrations) {
                User user = dataManager.getUserById(reg.getStudentId());
                String name  = "Unknown";
                String roll  = "N/A";
                if (user instanceof Student) {
                    Student s = (Student) user;
                    name = s.getName();
                    roll = s.getRollNo();
                }
                writer.write(String.format(
                        "%-6d  %-20s  %-20s  %-12s  %s",
                        rowNum++,
                        roll,
                        name,
                        reg.getFormattedDate(),
                        reg.isAttended() ? "YES ✓" : "NO"));
                writer.newLine();
            }

            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("Report generated: "
                    + DateTimeUtils.formatFull(ZonedDateTime.now(
                    Event.IST)));
            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();

            Log.i(TAG, "TXT report saved: " + reportFile.getAbsolutePath());
            return reportFile;

        } catch (IOException e) {
            // Wrap in our custom checked exception
            throw new FileStorageException(
                    reportFile.getName(),
                    "TXT report write failed: " + e.getMessage(), e);
        } finally {
            // Always close writer — even if exception occurred
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close TXT writer.");
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // CSV Report
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Generates a CSV attendance report, importable into Excel/Sheets.
     *
     * Saved to: getExternalFilesDir()/Reports/{eventTitle}_report.csv
     *
     * OOP Concepts:
     * - File Handling: BufferedWriter writes comma-separated values
     * - Exception Handling: IOException → FileStorageException
     * - Inheritance: User cast to Student for roll number
     *
     * @param context     Android context
     * @param event       the event to report on
     * @param dataManager singleton DataManager
     * @return the generated CSV File
     * @throws FileStorageException if writing fails
     */
    public static File generateCsvReport(Context context,
                                         Event event,
                                         DataManager dataManager)
            throws FileStorageException {

        File reportsDir = new File(
                context.getExternalFilesDir(null), "Reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        String safeTitle = event.getTitle()
                .replaceAll("[^a-zA-Z0-9_\\-]", "_");
        File csvFile = new File(reportsDir, safeTitle + "_report.csv");

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(csvFile));

            // ── Event metadata rows ────────────────────────────────────
            writer.write("Event Title," + escapeCsv(event.getTitle()));
            writer.newLine();
            // POLYMORPHIC CALL
            writer.write("Event Type," + escapeCsv(event.getEventType()));
            writer.newLine();
            writer.write("Department,"
                    + escapeCsv(event.getDepartment()));
            writer.newLine();
            writer.write("Venue," + escapeCsv(event.getVenue()));
            writer.newLine();
            writer.write("Start Date,"
                    + escapeCsv(DateTimeUtils.formatFull(
                    event.getStartDateTime())));
            writer.newLine();
            writer.write("End Date,"
                    + escapeCsv(DateTimeUtils.formatFull(
                    event.getEndDateTime())));
            writer.newLine();
            writer.write("Max Capacity,"
                    + event.getMaxCapacity());
            writer.newLine();
            writer.write("Status," + event.getStatus());
            writer.newLine();
            writer.newLine();

            // ── Attendance summary ─────────────────────────────────────
            List<Registration> registrations =
                    dataManager.getRegistrationsForEvent(event.getId());
            int attended = 0;
            for (Registration r : registrations) {
                if (r.isAttended()) attended++;
            }

            writer.write("Total Registered,"
                    + registrations.size());
            writer.newLine();
            writer.write("Total Attended," + attended);
            writer.newLine();
            writer.newLine();

            // ── Column headers ─────────────────────────────────────────
            writer.write("Roll Number,Student Name,"
                    + "Registration Date,Attended");
            writer.newLine();

            // ── Data rows ─────────────────────────────────────────────
            for (Registration reg : registrations) {
                User user   = dataManager.getUserById(reg.getStudentId());
                String name = "Unknown";
                String roll = "N/A";

                // OOP Concept: Inheritance — User downcast to Student
                if (user instanceof Student) {
                    Student s = (Student) user;
                    name = s.getName();
                    roll = s.getRollNo();
                }

                writer.write(
                        escapeCsv(roll) + ","
                                + escapeCsv(name) + ","
                                + escapeCsv(reg.getFormattedDate()) + ","
                                + (reg.isAttended() ? "Yes" : "No"));
                writer.newLine();
            }

            Log.i(TAG, "CSV report saved: " + csvFile.getAbsolutePath());
            return csvFile;

        } catch (IOException e) {
            throw new FileStorageException(
                    csvFile.getName(),
                    "CSV report write failed: " + e.getMessage(), e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close CSV writer.");
                }
            }
        }
    }

    /**
     * Escapes a value for safe CSV inclusion.
     * Wraps in quotes if it contains commas, quotes, or newlines.
     *
     * @param value the raw string value
     * @return CSV-safe string
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}