package com.svcet.campus.utils;

import com.svcet.campus.model.Event;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for all date/time operations used across the app.
 * All operations use IST (Asia/Kolkata) timezone.
 *
 * OOP Concepts: Utility class, Encapsulation, Packages
 */
public class DateTimeUtils {

    // Private constructor — never instantiated
    private DateTimeUtils() {}

    // ── Formatters ────────────────────────────────────────────────────────
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("hh:mm a");

    public static final DateTimeFormatter FULL_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    /**
     * Formats a ZonedDateTime to a readable date string.
     * e.g., "15/10/2025"
     */
    public static String formatDate(ZonedDateTime dt) {
        if (dt == null) return "N/A";
        return dt.format(DATE_FORMATTER);
    }

    /**
     * Formats a ZonedDateTime to a readable time string.
     * e.g., "10:30 AM"
     */
    public static String formatTime(ZonedDateTime dt) {
        if (dt == null) return "N/A";
        return dt.format(TIME_FORMATTER);
    }

    /**
     * Formats a ZonedDateTime to a full display string.
     * e.g., "15 Oct 2025, 10:30 AM"
     */
    public static String formatFull(ZonedDateTime dt) {
        if (dt == null) return "N/A";
        return dt.format(FULL_FORMATTER);
    }

    /**
     * Returns a human-readable countdown string.
     * e.g., "Starts in 3 days", "Starts in 5 hours", "Starting soon"
     *
     * @param startDateTime the event start time
     * @return countdown string
     */
    public static String getCountdown(ZonedDateTime startDateTime) {
        if (startDateTime == null) return "";

        ZonedDateTime now = ZonedDateTime.now(Event.IST);

        if (now.isAfter(startDateTime)) return "Event started";

        long days    = ChronoUnit.DAYS.between(now, startDateTime);
        long hours   = ChronoUnit.HOURS.between(now, startDateTime) % 24;
        long minutes = ChronoUnit.MINUTES.between(now, startDateTime) % 60;

        if (days > 0) {
            return "Starts in " + days + (days == 1 ? " day" : " days");
        } else if (hours > 0) {
            return "Starts in " + hours + (hours == 1 ? " hour" : " hours");
        } else if (minutes > 0) {
            return "Starts in " + minutes + " min";
        } else {
            return "Starting soon";
        }
    }

    /**
     * Builds a ZonedDateTime in IST from separate date/time component strings.
     *
     * @param day    day of month (1–31)
     * @param month  month (1–12)
     * @param year   4-digit year
     * @param hour   hour in 24hr format (0–23)
     * @param minute minute (0–59)
     * @return ZonedDateTime in IST, or null if inputs are invalid
     */
    public static ZonedDateTime buildDateTime(int day, int month, int year,
                                              int hour, int minute) {
        try {
            return ZonedDateTime.of(year, month, day, hour, minute, 0, 0,
                    Event.IST);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Returns true if the given ZonedDateTime is in the future (after now IST).
     */
    public static boolean isFuture(ZonedDateTime dt) {
        if (dt == null) return false;
        return dt.isAfter(ZonedDateTime.now(Event.IST));
    }
}