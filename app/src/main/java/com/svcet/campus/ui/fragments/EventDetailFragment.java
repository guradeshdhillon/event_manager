package com.svcet.campus.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentEventDetailBinding;
import com.svcet.campus.exceptions.AlreadyRegisteredException;
import com.svcet.campus.exceptions.EventFullException;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.exceptions.RegistrationDeadlinePassedException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.repository.RegistrationManager;
import com.svcet.campus.utils.DateTimeUtils;

/**
 * Shows full details of a single event and handles registration.
 *
 * OOP Concepts Demonstrated:
 * - Polymorphism: event.getTypeSpecificInfo() dispatches to correct subclass
 * - Exception Handling: 4 custom exceptions caught with individual messages
 * - Interfaces: RegistrationManager calls event.registerStudent()
 *   (Registrable interface method) internally
 * - File Handling: registration saved to JSON via RegistrationManager
 * - Abstract Class: 'event' variable is of type Event (abstract)
 */
public class EventDetailFragment extends Fragment {

    // Key for the event ID passed via Bundle (Fragment arguments)
    private static final String ARG_EVENT_ID = "event_id";

    private FragmentEventDetailBinding binding;
    private DataManager dataManager;
    private RegistrationManager registrationManager;

    private Event event;          // abstract type — runtime subclass
    private String currentUserId;
    private boolean isRegistered  = false;

    // ─────────────────────────────────────────────────────────────────────
    // Factory method — preferred over direct constructor for Fragments
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Creates a new EventDetailFragment with the event ID bundled as argument.
     *
     * OOP Concept: Static factory method (alternative to constructor)
     *
     * @param eventId the ID of the event to display
     * @return configured EventDetailFragment instance
     */
    public static EventDetailFragment newInstance(String eventId) {
        EventDetailFragment fragment = new EventDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        fragment.setArguments(args);
        return fragment;
    }

    public EventDetailFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEventDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager         = DataManager.getInstance(requireContext());
        registrationManager = new RegistrationManager(dataManager);

        // ── Load event by ID ───────────────────────────────────────────
        String eventId = getArguments() != null
                ? getArguments().getString(ARG_EVENT_ID) : null;

        if (eventId == null) {
            Toast.makeText(requireContext(),
                    "Event not found.", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return;
        }

        // 'event' is declared as abstract Event type.
        // At runtime it holds the correct subclass (Hackathon/Workshop/Lecture).
        event = dataManager.getEventById(eventId);

        if (event == null) {
            Toast.makeText(requireContext(),
                    "Event no longer exists.", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return;
        }
        // Add this block at the TOP of onViewCreated(), right after
// event = dataManager.getEventById(eventId); and the null check:

// ── Redirect Organizer to Management screen ────────────────────────
// Organizers should use EventManagementFragment, not the student view
        User sessionUser = dataManager.getCurrentUser();
        if (sessionUser != null
                && User.ROLE_ORGANIZER.equals(sessionUser.getRole())) {
            // Replace this fragment with the management screen
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.main_fragment_container,
                            EventManagementFragment.newInstance(eventId))
                    .commit();
            return;
        }

        event.refreshStatus();

        // Get current student's ID for registration checks
        User currentUser = dataManager.getCurrentUser();
        currentUserId = currentUser != null ? currentUser.getId() : "";

        // Populate UI
        populateEventDetails();
        checkRegistrationStatus();
        setupButtons();
    }

    // ─────────────────────────────────────────────────────────────────────
    // UI Population
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Populates all views with event data.
     *
     * KEY POLYMORPHISM MOMENT:
     * - event.getEventType()        → "Hackathon" / "Workshop" / "Guest Lecture"
     * - event.getTypeSpecificInfo() → returns subclass-specific text at runtime
     *
     * Both calls dispatch to the correct subclass without any instanceof checks.
     * This is runtime polymorphism / dynamic dispatch in action.
     */
    private void populateEventDetails() {

        // ── Header ─────────────────────────────────────────────────────

        // POLYMORPHIC CALL — getEventType() dispatches to subclass at runtime
        String eventType = event.getEventType();
        binding.tvEventTypeBadge.setText(eventType);

        binding.tvDetailTitle.setText(event.getTitle());
        binding.tvDetailDept.setText(event.getDepartment());

        // ── Status row ─────────────────────────────────────────────────
        binding.tvDetailStatus.setText(event.getStatus());
        binding.tvDetailStatus.setTextColor(getStatusColor(event.getStatus()));

        binding.tvDetailSeats.setText(
                String.valueOf(event.getRemainingSeats()));

        binding.tvDetailCountdown.setText(
                DateTimeUtils.getCountdown(event.getStartDateTime()));

        // ── Description ────────────────────────────────────────────────
        binding.tvDetailDescription.setText(event.getDescription());

        // ── Date/Time/Venue ────────────────────────────────────────────
        binding.tvDetailStart.setText(
                DateTimeUtils.formatFull(event.getStartDateTime()));
        binding.tvDetailEnd.setText(
                DateTimeUtils.formatFull(event.getEndDateTime()));
        binding.tvDetailVenue.setText(event.getVenue());

        // ── Type-specific info — RUNTIME POLYMORPHISM ──────────────────
        // getTypeSpecificInfo() returns completely different text per subclass:
        // HackathonEvent  → "Team Size: 3\nPrizes: ₹10,000..."
        // WorkshopEvent   → "Duration: 7.0 hours\nPrerequisites: Basic Java"
        // GuestLectureEvent → "Speaker: Dr. Priya Sharma\nBio: ..."
        // The adapter doesn't know or care which subclass it is.
        binding.tvTypeInfoTitle.setText(eventType + " Details");
        binding.tvTypeSpecificInfo.setText(event.getTypeSpecificInfo());

        // Set hero banner color based on event type
        binding.layoutHero.setBackgroundColor(getTypeColor(eventType));
    }

    /**
     * Checks whether the current student is already registered
     * and updates button states accordingly.
     */
    private void checkRegistrationStatus() {
        isRegistered = dataManager.isStudentRegistered(
                currentUserId, event.getId());
        updateButtonState();
    }

    /**
     * Updates Register / Cancel buttons based on current state.
     *
     * Button states:
     * - Not registered + open     → "Register" enabled
     * - Already registered        → "Registered ✓" disabled + "Cancel" shown
     * - Event full                 → "Event Full" disabled
     * - Event not UPCOMING         → "Registration Closed" disabled
     */
    private void updateButtonState() {
        if (isRegistered) {
            binding.btnRegister.setText("✓ Registered");
            binding.btnRegister.setEnabled(false);
            binding.btnRegister.setAlpha(0.6f);
            binding.btnCancelRegistration.setVisibility(View.VISIBLE);

        } else if (!Event.STATUS_UPCOMING.equals(event.getStatus())) {
            binding.btnRegister.setText("Registration Closed");
            binding.btnRegister.setEnabled(false);
            binding.btnRegister.setAlpha(0.5f);
            binding.btnCancelRegistration.setVisibility(View.GONE);

        } else if (event.getRemainingSeats() <= 0) {
            binding.btnRegister.setText("Event Full");
            binding.btnRegister.setEnabled(false);
            binding.btnRegister.setAlpha(0.5f);
            binding.btnCancelRegistration.setVisibility(View.GONE);

        } else {
            binding.btnRegister.setText("Register for this Event");
            binding.btnRegister.setEnabled(true);
            binding.btnRegister.setAlpha(1.0f);
            binding.btnCancelRegistration.setVisibility(View.GONE);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Button Handlers
    // ─────────────────────────────────────────────────────────────────────

    private void setupButtons() {

        // ── Back button ────────────────────────────────────────────────
        binding.tvBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        // ── Register button ────────────────────────────────────────────
        binding.btnRegister.setOnClickListener(v -> attemptRegistration());

        // ── Cancel registration button ─────────────────────────────────
        binding.btnCancelRegistration.setOnClickListener(v ->
                attemptCancellation());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Registration Logic
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Attempts to register the current student for this event.
     *
     * OOP Concepts:
     * - Exception Handling: 4 different custom exceptions caught individually,
     *   each showing a specific user-friendly message
     * - Interface (Registrable): RegistrationManager internally calls
     *   event.registerStudent() — the Registrable interface method
     * - File Handling: registration saved to registrations.json
     */
    private void attemptRegistration() {

        // Guard: only students can register
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null
                || !User.ROLE_STUDENT.equals(currentUser.getRole())) {
            Toast.makeText(requireContext(),
                    "Only students can register for events.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Call RegistrationManager — all exceptions caught here ──────
        try {
            registrationManager.registerStudentForEvent(
                    currentUserId, event.getId());

            // Success
            isRegistered = true;
            event = dataManager.getEventById(event.getId()); // reload updated event
            if (event != null) event.refreshStatus();
            updateButtonState();

            Toast.makeText(requireContext(),
                    "✅ Registered successfully for " + event.getTitle() + "!",
                    Toast.LENGTH_SHORT).show();

        } catch (EventFullException e) {
            // UNCHECKED custom exception — event has no more seats
            Toast.makeText(requireContext(),
                    "❌ " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } catch (AlreadyRegisteredException e) {
            // UNCHECKED custom exception — duplicate registration
            Toast.makeText(requireContext(),
                    "ℹ️ " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
            isRegistered = true;
            updateButtonState();

        } catch (RegistrationDeadlinePassedException e) {
            // UNCHECKED custom exception — event has started or ended
            Toast.makeText(requireContext(),
                    "⏰ " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            updateButtonState();

        } catch (FileStorageException e) {
            // CHECKED custom exception — disk write failed
            Toast.makeText(requireContext(),
                    "💾 Could not save registration: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } catch (IllegalArgumentException e) {
            // Safety net for event-not-found edge case
            Toast.makeText(requireContext(),
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Attempts to cancel the student's registration.
     *
     * OOP Concept: Exception Handling (RegistrationDeadlinePassedException,
     *              FileStorageException), File Handling
     */
    private void attemptCancellation() {
        try {
            registrationManager.cancelStudentRegistration(
                    currentUserId, event.getId());

            isRegistered = false;
            event = dataManager.getEventById(event.getId());
            if (event != null) event.refreshStatus();
            updateButtonState();

            Toast.makeText(requireContext(),
                    "Registration cancelled.",
                    Toast.LENGTH_SHORT).show();

        } catch (RegistrationDeadlinePassedException e) {
            Toast.makeText(requireContext(),
                    "Cannot cancel: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } catch (FileStorageException e) {
            Toast.makeText(requireContext(),
                    "Could not cancel: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

        } catch (IllegalArgumentException e) {
            Toast.makeText(requireContext(),
                    e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Color Helpers
    // ─────────────────────────────────────────────────────────────────────

    private int getTypeColor(String type) {
        switch (type) {
            case "Hackathon":     return Color.parseColor("#C62828");
            case "Workshop":      return Color.parseColor("#1A237E");
            case "Guest Lecture": return Color.parseColor("#1B5E20");
            default:              return Color.parseColor("#37474F");
        }
    }

    private int getStatusColor(String status) {
        switch (status) {
            case Event.STATUS_UPCOMING:  return Color.parseColor("#1976D2");
            case Event.STATUS_ONGOING:   return Color.parseColor("#F57C00");
            case Event.STATUS_COMPLETED: return Color.parseColor("#388E3C");
            case Event.STATUS_CANCELLED: return Color.parseColor("#D32F2F");
            default:                     return Color.parseColor("#757575");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}