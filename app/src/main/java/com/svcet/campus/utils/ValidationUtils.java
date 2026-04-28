package com.svcet.campus.utils;

/**
 * Utility class for input validation across all forms in the app.
 *
 * All methods are static — this class is never instantiated.
 *
 * OOP Concepts: Utility class, Encapsulation, Packages
 */
public class ValidationUtils {

    // Private constructor — prevents instantiation
    private ValidationUtils() {}

    /**
     * Validates an email address using a simple regex pattern.
     *
     * @param email the email string to validate
     * @return true if the format is valid
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        // Standard email pattern
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    /**
     * Validates a password — minimum 6 characters.
     *
     * @param password the password to validate
     * @return true if valid
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Validates a student roll number — must be non-empty,
     * at least 5 characters, alphanumeric.
     *
     * @param rollNo the roll number string
     * @return true if valid
     */
    public static boolean isValidRollNumber(String rollNo) {
        if (rollNo == null || rollNo.trim().isEmpty()) return false;
        return rollNo.trim().length() >= 5
                && rollNo.trim().matches("[a-zA-Z0-9]+");
    }

    /**
     * Validates a full name — must be at least 2 characters,
     * letters and spaces only.
     *
     * @param name the name to validate
     * @return true if valid
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        return name.trim().length() >= 2
                && name.trim().matches("[a-zA-Z ]+");
    }

    /**
     * Validates a phone number — exactly 10 digits.
     *
     * @param phone the phone number string
     * @return true if valid
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        return phone.trim().matches("[0-9]{10}");
    }

    /**
     * Returns true if the given string is null or empty after trimming.
     *
     * @param value the string to check
     * @return true if null or blank
     */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}