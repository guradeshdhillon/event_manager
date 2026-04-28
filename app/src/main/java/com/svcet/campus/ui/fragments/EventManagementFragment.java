package com.svcet.campus.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentEventManagementBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.RegistrationRow;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.CheckInManager;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.utils.DateTimeUtils;
import com.svcet.campus.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Organizer's full event management screen.
 *
 * Shows event details, registration list, check-in options,
 * and a "Conclude Event" button.
 *
 * OOP Concepts Demonstrated:
 * - Polymorphism: event.getTypeSpecificInfo() / getEventType()
 *   dispatches to correct subclass at runtime
 * - Exception Handling: FileStorageException caught on conclude
 * - File Handling: event status updated in all_events.json
 * - Inheritance: User downcast to Student for roll number display
 * - Classes & Objects: CheckInManager, RegistrationRow instances
 */
public class EventManagementFragment extends Fragment {

    private static final String ARG_EVENT_ID = "mgmt_event_id";

    private FragmentEventManagementBinding binding;
    private DataManager   dataManager;
    private CheckInManager checkInManager;

    private Event  event;
    private String eventId;

    // ── Factory method ─────────────────────────────────────────────────
    public static EventManagementFragment newInstance(String eventId) {
        EventManagementFragment fragment = new EventManagementFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        fragment.setArguments(args);
        return fragment;
    }

    public EventManagementFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEventManagementBinding.inflate(
                inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager    = DataManager.getInstance(requireContext());
        checkInManager = new CheckInManager(dataManager);

        eventId = getArguments() != null
                ? getArguments().getString(ARG_EVENT_ID) : null;

        if (eventId == null) {
            Toast.makeText(requireContext(),
                    "Event not found.", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        loadAndDisplayEvent();
        setupButtons();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh stats when returning from QR scanner
        if (eventId != null) loadAndDisplayEvent();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Data Loading & Display
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Loads event + registrations from DataManager and populates all views.
     *
     * OOP Concept: Polymorphism — event.getEventType() and
     *              event.getTypeSpecificInfo() dispatch to correct
     *              subclass (Hackathon/Workshop/GuestLecture) at runtime.
     */
    private void loadAndDisplayEvent() {
        // Reload fresh from DataManager (cache may be stale after check-in)
        dataManager.clearCache();
        event = dataManager.getEventById(eventId);

        if (event == null) {
            Toast.makeText(requireContext(),
                    "Event no longer exists.", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        event.refreshStatus();

        // ── Header ─────────────────────────────────────────────────────

        // POLYMORPHIC CALL — getEventType() dispatches to subclass
        String eventType = event.getEventType();
        binding.tvMgmtTypeBadge.setText(eventType);
        binding.tvMgmtTitle.setText(event.getTitle());
        binding.tvMgmtDeptDate.setText(
                event.getDepartment() + " · "
                        + DateTimeUtils.formatDate(event.getStartDateTime()));
        binding.layoutMgmtHero.setBackgroundColor(
                getTypeColor(eventType));

        // ── Stats ──────────────────────────────────────────────────────
        List<Registration> registrations =
                dataManager.getRegistrationsForEvent(eventId);
        int attendedCount = checkInManager.getAttendanceCount(eventId);

        binding.tvMgmtRegistered.setText(
                String.valueOf(registrations.size()));
        binding.tvMgmtAttended.setText(
                String.valueOf(attendedCount));
        binding.tvMgmtCapacity.setText(
                String.valueOf(event.getMaxCapacity()));
        binding.tvMgmtStatus.setText(event.getStatus());
        binding.tvMgmtStatus.setTextColor(
                getStatusColor(event.getStatus()));

        // ── Type-specific info — RUNTIME POLYMORPHISM ──────────────────
        // getTypeSpecificInfo() returns different content per subclass:
        // HackathonEvent → team size + prizes
        // WorkshopEvent  → duration + prerequisites
        // GuestLectureEvent → speaker name + bio
        binding.tvMgmtTypeInfoTitle.setText(eventType + " Details");
        binding.tvMgmtTypeInfo.setText(event.getTypeSpecificInfo());

        // ── Disable check-in buttons for non-active events ─────────────
        boolean isActive = Event.STATUS_UPCOMING.equals(event.getStatus())
                || Event.STATUS_ONGOING.equals(event.getStatus());

        binding.btnScanQr.setEnabled(isActive);
        binding.btnManualCheckin.setEnabled(isActive);
        binding.btnScanQr.setAlpha(isActive ? 1.0f : 0.4f);
        binding.btnManualCheckin.setAlpha(isActive ? 1.0f : 0.4f);

        // ── Registrations list ─────────────────────────────────────────
        populateRegistrationsList(registrations);
    }

    /**
     * Dynamically builds the registrations list inside the card.
     * Uses RegistrationRow helper to resolve student info from IDs.
     *
     * OOP Concept: Inheritance — User cast to Student to get rollNo;
     *              RegistrationRow object created (Classes & Objects)
     *
     * @param registrations the list of registrations for this event
     */
    private void populateRegistrationsList(List<Registration> registrations) {

        binding.layoutRegistrationsList.removeAllViews(); // clear old rows

        if (registrations.isEmpty()) {
            binding.tvNoRegistrations.setVisibility(View.VISIBLE);
            binding.layoutRegistrationsList.setVisibility(View.GONE);
            return;
        }

        binding.tvNoRegistrations.setVisibility(View.GONE);
        binding.layoutRegistrationsList.setVisibility(View.VISIBLE);

        // Build RegistrationRow objects by resolving student info
        List<RegistrationRow> rows = new ArrayList<>();
        for (Registration reg : registrations) {
            User user = dataManager.getUserById(reg.getStudentId());
            if (user instanceof Student) {
                Student s = (Student) user;
                rows.add(new RegistrationRow(reg, s.getName(), s.getRollNo()));
            } else {
                // User not found (e.g., deleted) — show placeholder
                rows.add(new RegistrationRow(reg,
                        "Unknown Student", "N/A"));
            }
        }

        // Create a view row for each RegistrationRow
        for (RegistrationRow row : rows) {
            View rowView = buildRegistrationRowView(row);
            binding.layoutRegistrationsList.addView(rowView);

            // Add thin divider between rows
            View divider = new View(requireContext());
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.parseColor("#F0F0F0"));
            binding.layoutRegistrationsList.addView(divider);
        }
    }

    /**
     * Inflates a single registration row view and binds data to it.
     *
     * @param row the RegistrationRow containing student + registration info
     * @return the inflated and populated View
     */
    private View buildRegistrationRowView(RegistrationRow row) {
        View rowView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_registration_row,
                        binding.layoutRegistrationsList, false);

        TextView tvDot      = rowView.findViewById(R.id.tv_attendance_dot);
        TextView tvRoll     = rowView.findViewById(R.id.tv_student_roll);
        TextView tvName     = rowView.findViewById(R.id.tv_student_name);
        TextView tvDate     = rowView.findViewById(R.id.tv_reg_date);
        TextView tvBadge    = rowView.findViewById(R.id.tv_attended_badge);

        tvRoll.setText(row.getStudentRollNo());
        tvName.setText(row.getStudentName());
        tvDate.setText("Registered: "
                + row.getRegistration().getFormattedDate());

        // Show green check or grey circle based on attendance
        if (row.getRegistration().isAttended()) {
            tvDot.setText("●");
            tvDot.setTextColor(Color.parseColor("#388E3C"));
            tvBadge.setVisibility(View.VISIBLE);
        } else {
            tvDot.setText("○");
            tvDot.setTextColor(Color.parseColor("#9E9E9E"));
            tvBadge.setVisibility(View.GONE);
        }

        return rowView;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Button Setup
    // ─────────────────────────────────────────────────────────────────────

    private void setupButtons() {

        // ── Back ───────────────────────────────────────────────────────
        binding.tvMgmtBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        // ── QR Scanner ─────────────────────────────────────────────────
        binding.btnScanQr.setOnClickListener(v -> openQRScanner());

        // ── Manual Check-in toggle ─────────────────────────────────────
        binding.btnManualCheckin.setOnClickListener(v -> toggleManualInput());

        // ── Confirm manual check-in ────────────────────────────────────
        binding.btnConfirmManual.setOnClickListener(v -> confirmManualCheckIn());

        // ── Conclude Event ─────────────────────────────────────────────
        binding.btnConcludeEvent.setOnClickListener(v -> concludeEvent());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Check-in Actions
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Opens the QR Scanner fragment for this event.
     */
    private void openQRScanner() {
        QRScannerFragment scannerFragment =
                QRScannerFragment.newInstance(
                        event.getId(), event.getTitle());

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, scannerFragment)
                .addToBackStack("scanner")
                .commit();
    }

    /**
     * Shows/hides the manual roll number input card.
     */
    private void toggleManualInput() {
        if (binding.cardManualInput.getVisibility() == View.GONE) {
            binding.cardManualInput.setVisibility(View.VISIBLE);
            binding.btnManualCheckin.setText("✏️  Hide Manual Input");
        } else {
            binding.cardManualInput.setVisibility(View.GONE);
            binding.btnManualCheckin.setText("✏️  Manual Check-in by Roll No.");
        }
    }

    /**
     * Reads the roll number from the input field and
     * calls CheckInManager.processManualCheckIn().
     *
     * OOP Concept: Exception Handling — CheckInResult status
     *              checked for all failure cases;
     *              FileStorageException handled inside CheckInManager
     */
    private void confirmManualCheckIn() {
        String rollNo = "";
        if (binding.etManualRoll.getText() != null) {
            rollNo = binding.etManualRoll.getText().toString().trim();
        }

        if (ValidationUtils.isEmpty(rollNo)) {
            binding.tilManualRoll.setError("Enter a roll number");
            return;
        }
        binding.tilManualRoll.setError(null);

        // Delegate to CheckInManager
        CheckInManager.CheckInResult result =
                checkInManager.processManualCheckIn(rollNo, event.getId());

        // Handle all result statuses
        switch (result.getStatus()) {

            case SUCCESS:
                Toast.makeText(requireContext(),
                        result.getMessage(), Toast.LENGTH_SHORT).show();
                binding.etManualRoll.setText(""); // clear input
                binding.cardManualInput.setVisibility(View.GONE);
                binding.btnManualCheckin.setText(
                        "✏️  Manual Check-in by Roll No.");
                // Refresh the whole screen to update attendance count + list
                loadAndDisplayEvent();
                break;

            case ALREADY_CHECKED_IN:
                Toast.makeText(requireContext(),
                        "ℹ️ " + result.getMessage(),
                        Toast.LENGTH_SHORT).show();
                break;

            case NOT_REGISTERED:
                binding.tilManualRoll.setError(
                        "Not registered for this event");
                Toast.makeText(requireContext(),
                        "❌ " + result.getMessage(),
                        Toast.LENGTH_LONG).show();
                break;

            case STUDENT_NOT_FOUND:
                binding.tilManualRoll.setError("Roll number not found");
                Toast.makeText(requireContext(),
                        "❌ " + result.getMessage(),
                        Toast.LENGTH_LONG).show();
                break;

            case SAVE_FAILED:
                Toast.makeText(requireContext(),
                        "💾 " + result.getMessage(),
                        Toast.LENGTH_LONG).show();
                break;

            default:
                Toast.makeText(requireContext(),
                        result.getMessage(), Toast.LENGTH_SHORT).show();
                break;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Conclude Event
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Marks the event as COMPLETED and saves to all_events.json.
     *
     * OOP Concepts:
     * - File Handling: event status updated in all_events.json
     * - Exception Handling: FileStorageException caught with user feedback
     */
    private void concludeEvent() {

        // Guard: confirm with the organizer via a simple toast prompt
        if (Event.STATUS_COMPLETED.equals(event.getStatus())) {
            Toast.makeText(requireContext(),
                    "This event is already concluded.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (Event.STATUS_CANCELLED.equals(event.getStatus())) {
            Toast.makeText(requireContext(),
                    "Cancelled events cannot be concluded.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Set status to COMPLETED
        event.setStatus(Event.STATUS_COMPLETED);

        // Save updated event to all_events.json
        // OOP Concept: File Handling + Exception Handling
        try {
            dataManager.saveEvent(event);

            Toast.makeText(requireContext(),
                    "🏁 Event concluded! Attendance: "
                            + checkInManager.getAttendanceCount(event.getId())
                            + " / " + event.getMaxCapacity(),
                    Toast.LENGTH_LONG).show();

            // Refresh display
            loadAndDisplayEvent();

            // Disable conclude button after use
            binding.btnConcludeEvent.setEnabled(false);
            binding.btnConcludeEvent.setAlpha(0.5f);
            binding.btnConcludeEvent.setText("✅ Event Concluded");

        } catch (FileStorageException e) {
            // Undo in-memory change since disk save failed
            event.setStatus(Event.STATUS_ONGOING);
            Toast.makeText(requireContext(),
                    "Failed to conclude event: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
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