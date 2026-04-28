package com.svcet.campus.ui.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentCreateEventBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.exceptions.InvalidEventDateException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.GuestLectureEvent;
import com.svcet.campus.model.HackathonEvent;
import com.svcet.campus.model.Organizer;
import com.svcet.campus.model.User;
import com.svcet.campus.model.WorkshopEvent;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.utils.DateTimeUtils;
import com.svcet.campus.utils.ValidationUtils;

import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.UUID;

/**
 * Fragment for creating a new tech event.
 *
 * The event type toggle dynamically shows/hides polymorphic fields.
 * On submit, the correct Event subclass is instantiated based on type
 * and saved via DataManager.
 *
 * OOP Concepts Demonstrated:
 * - POLYMORPHISM: creates HackathonEvent, WorkshopEvent, or GuestLectureEvent
 *   all stored as Event reference — runtime type determined by toggle
 * - ABSTRACT CLASS: Event is the declared type; subclass is the runtime type
 * - CONSTRUCTORS: parameterized constructors of each subclass called
 * - EXCEPTION HANDLING: InvalidEventDateException (checked) caught here;
 *   FileStorageException (checked) caught here with user feedback
 * - FILE HANDLING: event saved to all_events.json via DataManager
 * - INHERITANCE: each created object IS-A Event
 */
public class CreateEventFragment extends Fragment {

    private FragmentCreateEventBinding binding;
    private DataManager dataManager;

    // Currently selected event type string
    private String selectedType = "Workshop"; // default

    // Selected date/times from pickers (null until user picks them)
    private ZonedDateTime selectedStartDateTime = null;
    private ZonedDateTime selectedEndDateTime   = null;

    public CreateEventFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateEventBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        setupTypeToggle();
        setupDateTimePickers();

        binding.btnCreateEvent.setOnClickListener(v -> attemptCreateEvent());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Event Type Toggle — shows/hides polymorphic field cards
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Wires up the event type toggle to show/hide the relevant
     * type-specific field card.
     *
     * This is where the POLYMORPHIC creation choice happens at the UI level.
     * The user selects a type → we show different fields → we create
     * a different subclass on submit.
     */
    private void setupTypeToggle() {
        binding.toggleEventType.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {
                    if (!isChecked) return;

                    // Hide all type-specific cards first
                    binding.cardHackathon.setVisibility(View.GONE);
                    binding.cardWorkshop.setVisibility(View.GONE);
                    binding.cardLecture.setVisibility(View.GONE);

                    // Show the card matching the selected type
                    if (checkedId == R.id.btn_type_hackathon) {
                        selectedType = "Hackathon";
                        binding.cardHackathon.setVisibility(View.VISIBLE);

                    } else if (checkedId == R.id.btn_type_workshop) {
                        selectedType = "Workshop";
                        binding.cardWorkshop.setVisibility(View.VISIBLE);

                    } else if (checkedId == R.id.btn_type_lecture) {
                        selectedType = "Guest Lecture";
                        binding.cardLecture.setVisibility(View.VISIBLE);
                    }
                });

        // Workshop is default — show its card on load
        binding.cardWorkshop.setVisibility(View.VISIBLE);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Date & Time Pickers
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Sets up DatePickerDialog + TimePickerDialog chains for
     * both start and end date/time buttons.
     *
     * OOP Concept: Anonymous inner classes (listener pattern)
     */
    private void setupDateTimePickers() {

        // Start date/time picker
        binding.btnStartDate.setOnClickListener(v ->
                showDateTimePicker(true));

        // End date/time picker
        binding.btnEndDate.setOnClickListener(v ->
                showDateTimePicker(false));
    }

    /**
     * Shows a DatePickerDialog, then a TimePickerDialog in sequence.
     *
     * @param isStart true if picking start datetime, false for end
     */
    private void showDateTimePicker(boolean isStart) {
        Calendar cal = Calendar.getInstance();

        // Step 1: Pick Date
        DatePickerDialog datePicker = new DatePickerDialog(
                requireContext(),
                (dateView, year, month, dayOfMonth) -> {
                    // Step 2: After date chosen, pick Time
                    TimePickerDialog timePicker = new TimePickerDialog(
                            requireContext(),
                            (timeView, hourOfDay, minute) -> {

                                // Build ZonedDateTime in IST from selected values
                                // month+1 because Calendar months are 0-indexed
                                ZonedDateTime dt = DateTimeUtils.buildDateTime(
                                        dayOfMonth, month + 1, year,
                                        hourOfDay, minute);

                                if (dt == null) {
                                    Toast.makeText(requireContext(),
                                            "Invalid date/time selected",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                if (isStart) {
                                    selectedStartDateTime = dt;
                                    binding.tvStartDatetime.setText(
                                            "Start: " + DateTimeUtils.formatFull(dt));
                                } else {
                                    selectedEndDateTime = dt;
                                    binding.tvEndDatetime.setText(
                                            "End:   " + DateTimeUtils.formatFull(dt));
                                }
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            false // 12-hour format
                    );
                    timePicker.show();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        // Prevent past dates from being selected
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis());
        datePicker.show();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Event Creation — POLYMORPHIC subclass instantiation
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Reads all fields, validates them, then creates the correct
     * Event subclass based on selectedType.
     *
     * OOP Concept: POLYMORPHISM — the 'newEvent' variable is declared
     * as type Event (abstract), but at runtime it holds a
     * HackathonEvent, WorkshopEvent, or GuestLectureEvent.
     * This is classic runtime polymorphism (upcasting).
     */
    private void attemptCreateEvent() {

        // ── Read common fields ─────────────────────────────────────────
        String title       = getText(binding.etTitle);
        String description = getText(binding.etDescription);
        String venue       = getText(binding.etVenue);
        String dept        = getText(binding.etDept);
        String capacityStr = getText(binding.etCapacity);

        // ── Validate common fields ─────────────────────────────────────
        boolean hasError = false;

        if (ValidationUtils.isEmpty(title)) {
            binding.tilTitle.setError("Event title is required");
            hasError = true;
        } else { binding.tilTitle.setError(null); }
        // Add after the title empty check:
        if (title.length() < 5) {
            binding.tilTitle.setError("Title must be at least 5 characters");
            hasError = true;
        }
        if (ValidationUtils.isEmpty(description)) {
            binding.tilDescription.setError("Description is required");
            hasError = true;
        } else { binding.tilDescription.setError(null); }

        if (ValidationUtils.isEmpty(venue)) {
            binding.tilVenue.setError("Venue is required");
            hasError = true;
        } else { binding.tilVenue.setError(null); }

        if (ValidationUtils.isEmpty(dept)) {
            binding.tilDept.setError("Department is required");
            hasError = true;
        } else { binding.tilDept.setError(null); }

        // Parse capacity
        int maxCapacity = 0;
        try {
            maxCapacity = Integer.parseInt(capacityStr);
            if (maxCapacity <= 0) {
                binding.tilCapacity.setError("Capacity must be greater than 0");
                hasError = true;
            } else { binding.tilCapacity.setError(null); }
        } catch (NumberFormatException e) {
            binding.tilCapacity.setError("Enter a valid number");
            hasError = true;
        }

        // Validate dates selected
        if (selectedStartDateTime == null) {
            Toast.makeText(requireContext(),
                    "Please select a start date and time", Toast.LENGTH_SHORT).show();
            hasError = true;
        }
        if (selectedEndDateTime == null) {
            Toast.makeText(requireContext(),
                    "Please select an end date and time", Toast.LENGTH_SHORT).show();
            hasError = true;
        }

        if (hasError) return;

        // ── Get current organizer's ID ─────────────────────────────────
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null || !User.ROLE_ORGANIZER.equals(currentUser.getRole())) {
            Toast.makeText(requireContext(),
                    "Only organizers can create events.", Toast.LENGTH_SHORT).show();
            return;
        }
        String organizerId = currentUser.getId();

        // ── Generate unique event ID ───────────────────────────────────
        String eventId = UUID.randomUUID().toString();

        // ── POLYMORPHIC CREATION: build the correct subclass ───────────
        // 'newEvent' is declared as Event (abstract base class).
        // At runtime it will be a HackathonEvent, WorkshopEvent,
        // or GuestLectureEvent — this is UPCASTING / runtime polymorphism.
        Event newEvent = null;

        try {
            switch (selectedType) {

                case "Hackathon":
                    newEvent = buildHackathonEvent(eventId, title, description,
                            venue, maxCapacity, dept, organizerId);
                    break;

                case "Workshop":
                    newEvent = buildWorkshopEvent(eventId, title, description,
                            venue, maxCapacity, dept, organizerId);
                    break;

                case "Guest Lecture":
                    newEvent = buildGuestLectureEvent(eventId, title, description,
                            venue, maxCapacity, dept, organizerId);
                    break;
            }

        } catch (InvalidEventDateException e) {
            // CHECKED EXCEPTION — must be caught
            // Thrown by Event's parameterized constructor when dates are invalid
            Toast.makeText(requireContext(),
                    "Invalid dates: " + e.getReason(), Toast.LENGTH_LONG).show();
            return;
        }

        if (newEvent == null) return; // type-specific validation failed

        // ── Validate the event using polymorphic validateEvent() ───────
        // This calls HackathonEvent.validateEvent() or WorkshopEvent.validateEvent()
        // depending on the runtime type — RUNTIME POLYMORPHISM
        if (!newEvent.validateEvent()) {
            Toast.makeText(requireContext(),
                    "Please check all type-specific fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Save to all_events.json ────────────────────────────────────
        try {
            dataManager.saveEvent(newEvent);
            Toast.makeText(requireContext(),
                    "✅ Event created successfully!", Toast.LENGTH_SHORT).show();
            clearForm();

        } catch (FileStorageException e) {
            // CHECKED EXCEPTION — file write failed
            Toast.makeText(requireContext(),
                    "Failed to save event: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Type-specific Builders — each creates the correct subclass
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Reads hackathon-specific fields and constructs a HackathonEvent.
     * Returns null if hackathon-specific validation fails.
     *
     * OOP Concept: Parameterized constructor of HackathonEvent,
     *              InvalidEventDateException (checked) propagated
     */
    private HackathonEvent buildHackathonEvent(String id, String title,
                                               String desc, String venue, int capacity, String dept,
                                               String organizerId) throws InvalidEventDateException {

        String teamSizeStr = getText(binding.etTeamSize);
        String prize       = getText(binding.etPrize);

        int teamSize = 2; // default
        try {
            teamSize = Integer.parseInt(teamSizeStr);
            if (teamSize < 1 || teamSize > 10) {
                binding.tilTeamSize.setError("Team size must be between 1 and 10");
                return null;
            }
            binding.tilTeamSize.setError(null);
        } catch (NumberFormatException e) {
            binding.tilTeamSize.setError("Enter a valid team size");
            return null;
        }

        // Parameterized constructor — may throw InvalidEventDateException
        return new HackathonEvent(id, title, desc,
                selectedStartDateTime, selectedEndDateTime,
                venue, capacity, dept, organizerId,
                teamSize, prize);
    }

    /**
     * Reads workshop-specific fields and constructs a WorkshopEvent.
     *
     * OOP Concept: Parameterized constructor of WorkshopEvent
     */
    private WorkshopEvent buildWorkshopEvent(String id, String title,
                                             String desc, String venue, int capacity, String dept,
                                             String organizerId) throws InvalidEventDateException {

        String prereqs      = getText(binding.etPrerequisites);
        String durationStr  = getText(binding.etDuration);

        float duration = 1.0f;
        try {
            duration = Float.parseFloat(durationStr);
            if (duration <= 0 || duration > 24) {
                binding.tilDuration.setError("Duration must be between 0 and 24 hours");
                return null;
            }
            binding.tilDuration.setError(null);
        } catch (NumberFormatException e) {
            binding.tilDuration.setError("Enter a valid duration (e.g., 3.5)");
            return null;
        }

        if (prereqs.isEmpty()) prereqs = "None";

        return new WorkshopEvent(id, title, desc,
                selectedStartDateTime, selectedEndDateTime,
                venue, capacity, dept, organizerId,
                prereqs, duration);
    }

    /**
     * Reads guest lecture-specific fields and constructs a GuestLectureEvent.
     *
     * OOP Concept: Parameterized constructor of GuestLectureEvent
     */
    private GuestLectureEvent buildGuestLectureEvent(String id, String title,
                                                     String desc, String venue, int capacity, String dept,
                                                     String organizerId) throws InvalidEventDateException {

        String speakerName = getText(binding.etSpeakerName);
        String speakerBio  = getText(binding.etSpeakerBio);

        if (ValidationUtils.isEmpty(speakerName)) {
            binding.tilSpeakerName.setError("Speaker name is required");
            return null;
        }
        binding.tilSpeakerName.setError(null);

        return new GuestLectureEvent(id, title, desc,
                selectedStartDateTime, selectedEndDateTime,
                venue, capacity, dept, organizerId,
                speakerName, speakerBio);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────

    /** Extracts trimmed text from a TextInputEditText safely. */
    private String getText(
            com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    /** Resets the form after successful event creation. */
    private void clearForm() {
        binding.etTitle.setText("");
        binding.etDescription.setText("");
        binding.etVenue.setText("");
        binding.etDept.setText("");
        binding.etCapacity.setText("");
        binding.etTeamSize.setText("");
        binding.etPrize.setText("");
        binding.etPrerequisites.setText("");
        binding.etDuration.setText("");
        binding.etSpeakerName.setText("");
        binding.etSpeakerBio.setText("");
        binding.tvStartDatetime.setText("");
        binding.tvEndDatetime.setText("");
        selectedStartDateTime = null;
        selectedEndDateTime   = null;
        // Reset toggle to Workshop
        binding.toggleEventType.check(R.id.btn_type_workshop);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}