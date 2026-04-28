package com.svcet.campus.repository;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Feedback;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.User;
import com.svcet.campus.utils.GsonProvider;
import com.svcet.campus.utils.SeedDataProvider;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton repository that handles ALL file read/write operations.
 *
 * All data is persisted as JSON files in the app's internal storage
 * directory (context.getFilesDir()), using Gson for serialization.
 *
 * SINGLETON PATTERN: Only one DataManager instance exists in the app.
 * All UI and business logic accesses data through this single instance.
 *
 * OOP Concepts Demonstrated:
 * ─ File Handling: BufferedReader/BufferedWriter for JSON I/O
 * ─ Exception Handling: try-catch-finally, custom exceptions,
 *                       FileNotFoundException, IOException,
 *                       JsonSyntaxException all handled
 * ─ Singleton Pattern (Classes & Objects)
 * ─ Encapsulation: all file operations hidden behind clean methods
 * ─ Packages: repository layer isolated from UI
 */
public class DataManager {

    private static final String TAG = "DataManager";

    // ── File names (stored in context.getFilesDir()) ──────────────────────
    private static final String FILE_EVENTS        = "all_events.json";
    private static final String FILE_USERS         = "users.json";
    private static final String FILE_REGISTRATIONS = "registrations.json";
    private static final String FILE_FEEDBACK      = "feedback.json";
    private static final String FILE_CURRENT_USER  = "current_user.json";

    // ── Singleton instance ─────────────────────────────────────────────────
    private static DataManager instance;

    // ── Dependencies ───────────────────────────────────────────────────────
    private final Context context;   // application context (no memory leaks)
    private final Gson gson;         // configured Gson instance

    // ── In-memory cache (avoids repeated disk reads) ───────────────────────
    private List<Event>        cachedEvents;
    private List<User>         cachedUsers;
    private List<Registration> cachedRegistrations;
    private List<Feedback>     cachedFeedback;

    // ─────────────────────────────────────────────────────────────────────
    // SINGLETON: Private constructor — no direct instantiation allowed
    // ─────────────────────────────────────────────────────────────────────
    // Add this field near the top of DataManager:
    private boolean storageErrorOccurred = false;

    // Add this getter:
    public boolean wasStorageErrorOccurred() {
        return storageErrorOccurred;
    }

    public void clearStorageError() {
        storageErrorOccurred = false;
    }
    private DataManager(Context context) {
        // Use application context to avoid Activity memory leaks
        this.context = context.getApplicationContext();
        this.gson    = GsonProvider.getGson();
    }

    /**
     * Returns the single DataManager instance.
     * Creates it on first call (lazy initialization).
     *
     * @param context any Android context
     * @return the singleton DataManager
     */
    public static synchronized DataManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataManager(context);
        }
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────
    // INITIALIZATION — called once on app start
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Initializes the repository on first launch.
     * If no data files exist, seeds sample data.
     * If files exist but are corrupted, resets to empty + logs warning.
     *
     * Call this from SplashActivity before navigating anywhere.
     *
     * OOP Concept: Exception Handling — try-catch-finally
     */
    public void initializeIfFirstLaunch() {
        File eventsFile = new File(context.getFilesDir(), FILE_EVENTS);

        if (!eventsFile.exists()) {
            Log.i(TAG, "First launch detected — seeding sample data.");

            // Write seed events
            List<Event> seedEvents = SeedDataProvider.createSeedEvents();
            try {
                writeEventsToFile(seedEvents);
            } catch (FileStorageException e) {
                Log.e(TAG, "Failed to write seed events: " + e.getMessage());
            }

            // Write seed users
            List<User> seedUsers = SeedDataProvider.createSeedUsers();
            try {
                writeUsersToFile(seedUsers);
            } catch (FileStorageException e) {
                Log.e(TAG, "Failed to write seed users: " + e.getMessage());
            }

            // Initialize empty registrations and feedback files
            try {
                writeRegistrationsToFile(new ArrayList<>());
                writeFeedbackToFile(new ArrayList<>());
            } catch (FileStorageException e) {
                Log.e(TAG, "Failed to initialize empty files: " + e.getMessage());
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── EVENTS ────────────────────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Reads all events from the JSON file.
     * Returns cached list if already loaded.
     * Falls back to empty list on any read/parse failure.
     *
     * OOP Concept: File Handling (FileReader, BufferedReader),
     *              Exception Handling (FileNotFoundException,
     *              IOException, JsonSyntaxException)
     *
     * @return List of all Event objects
     */
    public List<Event> getAllEvents() {
        if (cachedEvents != null) {
            return cachedEvents; // return in-memory cache
        }

        BufferedReader reader = null;

        try {
            File file = new File(context.getFilesDir(), FILE_EVENTS);

            if (!file.exists()) {
                Log.w(TAG, FILE_EVENTS + " not found. Returning empty list.");
                cachedEvents = new ArrayList<>();
                return cachedEvents;
            }

            // Open file for reading
            reader = new BufferedReader(new FileReader(file));

            // Build the full JSON string
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            String json = jsonBuilder.toString().trim();

            if (json.isEmpty()) {
                cachedEvents = new ArrayList<>();
                return cachedEvents;
            }

            // Deserialize JSON → List<Event> using our polymorphic adapter
            Type listType = new TypeToken<List<Event>>() {}.getType();
            cachedEvents  = gson.fromJson(json, listType);

            if (cachedEvents == null) {
                cachedEvents = new ArrayList<>();
            }

            // Refresh status of each event based on current time
            for (Event e : cachedEvents) {
                e.refreshStatus();
            }

            Log.i(TAG, "Loaded " + cachedEvents.size() + " events from file.");

        } catch (FileNotFoundException e) {
            Log.e(TAG, "Events file not found: " + e.getMessage());
            cachedEvents = new ArrayList<>();

        } catch (JsonSyntaxException e) {
            Log.e(TAG, "Events file corrupted: " + e.getMessage());
            cachedEvents = new ArrayList<>();
            resetCorruptedFile(FILE_EVENTS);
            // Notify UI layer via a flag so SplashActivity can show Toast
            storageErrorOccurred = true; // add this boolean field to DataManager
        } catch (IOException e) {
            Log.e(TAG, "IO error reading events: " + e.getMessage());
            cachedEvents = new ArrayList<>();

        } finally {
            // Always close the reader — even if an exception occurred
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close events reader: " + e.getMessage());
                }
            }
        }

        return cachedEvents;
    }

    /**
     * Saves an event (adds if new, updates if ID already exists).
     *
     * @param event the Event to save
     * @throws FileStorageException if write fails
     */
    public void saveEvent(Event event) throws FileStorageException {
        List<Event> events = getAllEvents();

        // Check if event with same ID already exists → update it
        boolean updated = false;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getId().equals(event.getId())) {
                events.set(i, event);
                updated = true;
                break;
            }
        }

        if (!updated) {
            events.add(event); // new event
        }

        writeEventsToFile(events);
        cachedEvents = events; // update cache
    }

    /**
     * Deletes an event by its ID.
     *
     * @param eventId the ID of the event to delete
     * @throws FileStorageException if write fails
     */
    public void deleteEvent(String eventId) throws FileStorageException {
        List<Event> events = getAllEvents();
        events.removeIf(e -> e.getId().equals(eventId));
        writeEventsToFile(events);
        cachedEvents = events;
    }

    /**
     * Finds a single event by its ID.
     *
     * @param eventId the event ID to search for
     * @return the Event, or null if not found
     */
    public Event getEventById(String eventId) {
        for (Event e : getAllEvents()) {
            if (e.getId().equals(eventId)) {
                return e;
            }
        }
        return null;
    }

    /**
     * Writes the full events list to the JSON file.
     *
     * OOP Concept: File Handling (FileWriter, BufferedWriter),
     *              Exception Handling (throws FileStorageException)
     *
     * @param events the list to write
     * @throws FileStorageException if write fails
     */
    private void writeEventsToFile(List<Event> events) throws FileStorageException {
        BufferedWriter writer = null;

        try {
            File file = new File(context.getFilesDir(), FILE_EVENTS);
            writer     = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(events));
            Log.i(TAG, "Saved " + events.size() + " events to file.");

        } catch (IOException e) {
            // Wrap in our custom checked exception for callers to handle
            throw new FileStorageException(FILE_EVENTS,
                    "Write failed: " + e.getMessage(), e);
        } finally {
            // Always attempt to close writer
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close events writer: " + e.getMessage());
                }
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── USERS ─────────────────────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Reads all users from the JSON file.
     *
     * @return List of all User objects (Students + Organizers)
     */
    public List<User> getAllUsers() {
        if (cachedUsers != null) {
            return cachedUsers;
        }

        BufferedReader reader = null;

        try {
            File file = new File(context.getFilesDir(), FILE_USERS);

            if (!file.exists()) {
                cachedUsers = new ArrayList<>();
                return cachedUsers;
            }

            reader = new BufferedReader(new FileReader(file));
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            String json = jsonBuilder.toString().trim();
            if (json.isEmpty()) {
                cachedUsers = new ArrayList<>();
                return cachedUsers;
            }

            Type listType = new TypeToken<List<User>>() {}.getType();
            cachedUsers   = gson.fromJson(json, listType);

            if (cachedUsers == null) cachedUsers = new ArrayList<>();

        } catch (FileNotFoundException e) {
            Log.e(TAG, "Users file not found: " + e.getMessage());
            cachedUsers = new ArrayList<>();

        } catch (JsonSyntaxException e) {
            Log.e(TAG, "Users file corrupted: " + e.getMessage());
            cachedUsers = new ArrayList<>();
            resetCorruptedFile(FILE_USERS);

        } catch (IOException e) {
            Log.e(TAG, "IO error reading users: " + e.getMessage());
            cachedUsers = new ArrayList<>();

        } finally {
            if (reader != null) {
                try { reader.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close users reader: " + e.getMessage());
                }
            }
        }

        return cachedUsers;
    }

    /**
     * Saves a user (adds if new, updates if ID exists).
     *
     * @param user the User to save
     * @throws FileStorageException if write fails
     */
    public void saveUser(User user) throws FileStorageException {
        List<User> users = getAllUsers();

        boolean updated = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(user.getId())) {
                users.set(i, user);
                updated = true;
                break;
            }
        }

        if (!updated) users.add(user);

        writeUsersToFile(users);
        cachedUsers = users;
    }

    /**
     * Finds a User by email (used for login).
     *
     * @param email the email to search for
     * @return the User, or null if not found
     */
    public User getUserByEmail(String email) {
        for (User u : getAllUsers()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Finds a User by ID.
     *
     * @param userId the user ID
     * @return the User, or null if not found
     */
    public User getUserById(String userId) {
        for (User u : getAllUsers()) {
            if (u.getId().equals(userId)) {
                return u;
            }
        }
        return null;
    }

    private void writeUsersToFile(List<User> users) throws FileStorageException {
        BufferedWriter writer = null;
        try {
            File file = new File(context.getFilesDir(), FILE_USERS);
            writer    = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(users));
        } catch (IOException e) {
            throw new FileStorageException(FILE_USERS,
                    "Write failed: " + e.getMessage(), e);
        } finally {
            if (writer != null) {
                try { writer.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close users writer: " + e.getMessage());
                }
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── CURRENT USER SESSION ──────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Saves the currently logged-in user to a session file.
     * This is how we "remember" who is logged in across app restarts.
     *
     * @param user the logged-in user
     * @throws FileStorageException if write fails
     */
    public void saveCurrentUser(User user) throws FileStorageException {
        BufferedWriter writer = null;
        try {
            File file = new File(context.getFilesDir(), FILE_CURRENT_USER);
            writer    = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(user));
        } catch (IOException e) {
            throw new FileStorageException(FILE_CURRENT_USER,
                    "Could not save session: " + e.getMessage(), e);
        } finally {
            if (writer != null) {
                try { writer.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close session writer: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Reads the currently logged-in user from the session file.
     *
     * @return the current User, or null if no session exists
     */
    public User getCurrentUser() {
        BufferedReader reader = null;
        try {
            File file = new File(context.getFilesDir(), FILE_CURRENT_USER);
            if (!file.exists()) return null;

            reader = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);

            String json = sb.toString().trim();
            if (json.isEmpty()) return null;

            return gson.fromJson(json, User.class);

        } catch (IOException | JsonSyntaxException e) {
            Log.e(TAG, "Failed to read current user: " + e.getMessage());
            return null;
        } finally {
            if (reader != null) {
                try { reader.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close session reader: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Clears the current user session (logout).
     */
    public void clearCurrentUser() {
        File file = new File(context.getFilesDir(), FILE_CURRENT_USER);
        if (file.exists()) {
            boolean deleted = file.delete();
            Log.i(TAG, "Session cleared: " + deleted);
        }
        // Also clear all caches on logout
        clearCache();
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── REGISTRATIONS ─────────────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Reads all registrations from file.
     *
     * @return List of all Registration objects
     */
    public List<Registration> getAllRegistrations() {
        if (cachedRegistrations != null) return cachedRegistrations;

        BufferedReader reader = null;
        try {
            File file = new File(context.getFilesDir(), FILE_REGISTRATIONS);
            if (!file.exists()) {
                cachedRegistrations = new ArrayList<>();
                return cachedRegistrations;
            }

            reader = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);

            String json = sb.toString().trim();
            if (json.isEmpty()) {
                cachedRegistrations = new ArrayList<>();
                return cachedRegistrations;
            }

            Type listType       = new TypeToken<List<Registration>>() {}.getType();
            cachedRegistrations = gson.fromJson(json, listType);

            if (cachedRegistrations == null) cachedRegistrations = new ArrayList<>();

        } catch (FileNotFoundException e) {
            cachedRegistrations = new ArrayList<>();
        } catch (JsonSyntaxException e) {
            Log.e(TAG, "Registrations file corrupted.");
            cachedRegistrations = new ArrayList<>();
            resetCorruptedFile(FILE_REGISTRATIONS);
        } catch (IOException e) {
            cachedRegistrations = new ArrayList<>();
        } finally {
            if (reader != null) {
                try { reader.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close registrations reader.");
                }
            }
        }

        return cachedRegistrations;
    }

    /**
     * Saves a new registration.
     *
     * @param registration the Registration to add
     * @throws FileStorageException if write fails
     */
    public void saveRegistration(Registration registration) throws FileStorageException {
        List<Registration> registrations = getAllRegistrations();
        registrations.add(registration);
        writeRegistrationsToFile(registrations);
        cachedRegistrations = registrations;
    }

    /**
     * Updates an existing registration (e.g., mark attended = true).
     *
     * @param registration the updated Registration
     * @throws FileStorageException if write fails
     */
    public void updateRegistration(Registration registration) throws FileStorageException {
        List<Registration> registrations = getAllRegistrations();
        for (int i = 0; i < registrations.size(); i++) {
            if (registrations.get(i).getId().equals(registration.getId())) {
                registrations.set(i, registration);
                break;
            }
        }
        writeRegistrationsToFile(registrations);
        cachedRegistrations = registrations;
    }

    /**
     * Checks if a student is already registered for a specific event.
     *
     * @param studentId the student's ID
     * @param eventId   the event's ID
     * @return true if registration exists
     */
    public boolean isStudentRegistered(String studentId, String eventId) {
        for (Registration r : getAllRegistrations()) {
            if (r.getStudentId().equals(studentId)
                    && r.getEventId().equals(eventId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets all registrations for a specific student.
     *
     * @param studentId the student's ID
     * @return List of that student's registrations
     */
    public List<Registration> getRegistrationsForStudent(String studentId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : getAllRegistrations()) {
            if (r.getStudentId().equals(studentId)) {
                result.add(r);
            }
        }
        return result;
    }

    /**
     * Gets all registrations for a specific event.
     *
     * @param eventId the event's ID
     * @return List of registrations for that event
     */
    public List<Registration> getRegistrationsForEvent(String eventId) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : getAllRegistrations()) {
            if (r.getEventId().equals(eventId)) {
                result.add(r);
            }
        }
        return result;
    }

    private void writeRegistrationsToFile(List<Registration> regs)
            throws FileStorageException {
        BufferedWriter writer = null;
        try {
            File file = new File(context.getFilesDir(), FILE_REGISTRATIONS);
            writer    = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(regs));
        } catch (IOException e) {
            throw new FileStorageException(FILE_REGISTRATIONS,
                    "Write failed: " + e.getMessage(), e);
        } finally {
            if (writer != null) {
                try { writer.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close registrations writer.");
                }
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── FEEDBACK ──────────────────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Reads all feedback from file.
     *
     * @return List of all Feedback objects
     */
    public List<Feedback> getAllFeedback() {
        if (cachedFeedback != null) return cachedFeedback;

        BufferedReader reader = null;
        try {
            File file = new File(context.getFilesDir(), FILE_FEEDBACK);
            if (!file.exists()) {
                cachedFeedback = new ArrayList<>();
                return cachedFeedback;
            }

            reader = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);

            String json = sb.toString().trim();
            if (json.isEmpty()) {
                cachedFeedback = new ArrayList<>();
                return cachedFeedback;
            }

            Type listType  = new TypeToken<List<Feedback>>() {}.getType();
            cachedFeedback = gson.fromJson(json, listType);

            if (cachedFeedback == null) cachedFeedback = new ArrayList<>();

        } catch (IOException | JsonSyntaxException e) {
            Log.e(TAG, "Error reading feedback: " + e.getMessage());
            cachedFeedback = new ArrayList<>();
        } finally {
            if (reader != null) {
                try { reader.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close feedback reader.");
                }
            }
        }

        return cachedFeedback;
    }

    /**
     * Saves new feedback submitted by a student.
     *
     * @param feedback the Feedback to save
     * @throws FileStorageException if write fails
     */
    public void saveFeedback(Feedback feedback) throws FileStorageException {
        List<Feedback> feedbackList = getAllFeedback();
        feedbackList.add(feedback);
        writeFeedbackToFile(feedbackList);
        cachedFeedback = feedbackList;
    }

    /**
     * Checks if a student has already submitted feedback for an event.
     */
    public boolean hasFeedback(String studentId, String eventId) {
        for (Feedback f : getAllFeedback()) {
            if (f.getStudentId().equals(studentId)
                    && f.getEventId().equals(eventId)) {
                return true;
            }
        }
        return false;
    }

    private void writeFeedbackToFile(List<Feedback> feedbackList)
            throws FileStorageException {
        BufferedWriter writer = null;
        try {
            File file = new File(context.getFilesDir(), FILE_FEEDBACK);
            writer    = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(feedbackList));
        } catch (IOException e) {
            throw new FileStorageException(FILE_FEEDBACK,
                    "Write failed: " + e.getMessage(), e);
        } finally {
            if (writer != null) {
                try { writer.close(); }
                catch (IOException e) {
                    Log.e(TAG, "Failed to close feedback writer.");
                }
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // ── UTILITY METHODS ───────────────────────────────────────────────────
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Clears all in-memory caches.
     * Call this after logout or when data is known to be stale.
     */
    public void clearCache() {
        cachedEvents        = null;
        cachedUsers         = null;
        cachedRegistrations = null;
        cachedFeedback      = null;
        Log.i(TAG, "All caches cleared.");
    }

    /**
     * Deletes a corrupted file so the app can recover cleanly.
     * The next read will return an empty list instead of crashing.
     *
     * OOP Concept: Exception Handling — graceful degradation
     *
     * @param fileName the file to delete
     */
    private void resetCorruptedFile(String fileName) {
        File file = new File(context.getFilesDir(), fileName);
        if (file.exists()) {
            boolean deleted = file.delete();
            Log.w(TAG, "Corrupted file [" + fileName + "] deleted: " + deleted);
        }
    }

    /**
     * Returns the path of internal storage (useful for debugging/reports).
     *
     * @return absolute path string of getFilesDir()
     */
    public String getStoragePath() {
        return context.getFilesDir().getAbsolutePath();
    }
}