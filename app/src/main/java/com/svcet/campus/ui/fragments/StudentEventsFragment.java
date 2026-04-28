package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentStudentEventsBinding;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Student "My Events" screen.
 *
 * Shows two tabs of events:
 * - Upcoming: registered events that haven't happened yet
 * - Past: registered events that are completed
 *
 * Each card has context-sensitive action buttons:
 * - Upcoming → "My QR" (opens QR display for check-in)
 * - Past      → "Feedback" (opens feedback form)
 *
 * OOP Concepts:
 * - Polymorphism: MyEventsAdapter handles all Event subtypes uniformly
 * - File Handling: reads registrations.json + all_events.json
 * - Inheritance: Registration linked to Event via eventId
 * - Encapsulation: tab switching logic in switchToTab()
 */
public class StudentEventsFragment extends Fragment
        implements MyEventsAdapter.OnMyEventActionListener {

    private FragmentStudentEventsBinding binding;
    private DataManager dataManager;
    private MyEventsAdapter adapter;

    // Full lists loaded from DataManager
    private List<Event> upcomingEvents = new ArrayList<>();
    private List<Event> pastEvents     = new ArrayList<>();

    // Track active tab: true = upcoming, false = past
    private boolean showingUpcoming = true;

    public StudentEventsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentEventsBinding.inflate(
                inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // Setup RecyclerView
        binding.rvMyEvents.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        adapter = new MyEventsAdapter(new ArrayList<>(), this);
        binding.rvMyEvents.setAdapter(adapter);

        setupTabListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMyEvents(); // refresh when returning from QR/feedback screens
    }

    // ─────────────────────────────────────────────────────────────────────
    // Data Loading
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Loads the student's registered events by:
     * 1. Getting the student's registration records from DataManager
     * 2. Looking up each event by ID
     * 3. Splitting into upcoming and past lists
     *
     * OOP Concept: File Handling — reads registrations.json + all_events.json
     *              Polymorphism — events are stored/returned as Event references
     */
    private void loadMyEvents() {
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null) return;

        String studentId = currentUser.getId();

        // Get all registrations belonging to this student
        List<Registration> myRegistrations =
                dataManager.getRegistrationsForStudent(studentId);

        // Clear both lists before re-populating
        upcomingEvents.clear();
        pastEvents.clear();

        // For each registration, look up the actual event
        for (Registration reg : myRegistrations) {
            Event event = dataManager.getEventById(reg.getEventId());
            if (event == null) continue; // event was deleted — skip

            event.refreshStatus(); // update status from current time

            // Sort into upcoming vs past
            if (Event.STATUS_COMPLETED.equals(event.getStatus())
                    || Event.STATUS_CANCELLED.equals(event.getStatus())) {
                pastEvents.add(event);
            } else {
                // UPCOMING or ONGOING
                upcomingEvents.add(event);
            }
        }

        // Update header count
        int total = myRegistrations.size();
        binding.tvRegisteredCount.setText(
                total + " registration" + (total == 1 ? "" : "s"));

        // Display whichever tab is currently active
        displayCurrentTab();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Tab Switching
    // ─────────────────────────────────────────────────────────────────────

    private void setupTabListeners() {
        binding.tabUpcoming.setOnClickListener(v -> switchToTab(true));
        binding.tabPast.setOnClickListener(v -> switchToTab(false));
    }

    /**
     * Switches between Upcoming and Past tabs.
     * Updates tab text colors and refreshes the RecyclerView list.
     *
     * @param showUpcoming true to show upcoming, false for past
     */
    private void switchToTab(boolean showUpcoming) {
        showingUpcoming = showUpcoming;

        // Update tab styling
        if (showUpcoming) {
            binding.tabUpcoming.setTextColor(
                    requireContext().getColor(android.R.color.white));
            binding.tabUpcoming.setBackgroundColor(
                    android.graphics.Color.parseColor("#1A237E"));
            binding.tabPast.setTextColor(
                    android.graphics.Color.parseColor("#9E9E9E"));
            binding.tabPast.setBackgroundColor(
                    android.graphics.Color.WHITE);
        } else {
            binding.tabPast.setTextColor(
                    requireContext().getColor(android.R.color.white));
            binding.tabPast.setBackgroundColor(
                    android.graphics.Color.parseColor("#1A237E"));
            binding.tabUpcoming.setTextColor(
                    android.graphics.Color.parseColor("#9E9E9E"));
            binding.tabUpcoming.setBackgroundColor(
                    android.graphics.Color.WHITE);
        }

        displayCurrentTab();
    }

    /**
     * Pushes the correct list to the adapter and manages empty state.
     */
    private void displayCurrentTab() {
        List<Event> toShow = showingUpcoming ? upcomingEvents : pastEvents;

        if (toShow.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvMyEvents.setVisibility(View.GONE);
            binding.tvEmptyLabel.setText(
                    showingUpcoming
                            ? "No upcoming registrations"
                            : "No past events yet");
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvMyEvents.setVisibility(View.VISIBLE);
            adapter.updateList(toShow);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // MyEventsAdapter Callbacks
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Called when student taps "My QR" on an upcoming event card.
     * Opens QRDisplayFragment for that event.
     *
     * OOP Concept: Polymorphism — 'event' is any Event subtype;
     *              we only need getId() and getTitle() (defined in abstract Event)
     */
    @Override
    public void onShowQR(Event event) {
        QRDisplayFragment qrFragment = QRDisplayFragment.newInstance(
                event.getId(),
                event.getTitle()
        );

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, qrFragment)
                .addToBackStack("qr")
                .commit();
    }

    /**
     * Called when student taps "Feedback" on a completed event card.
     * Opens FeedbackFragment for that event.
     */
    @Override
    public void onGiveFeedback(Event event) {
        FeedbackFragment feedbackFragment = FeedbackFragment.newInstance(
                event.getId(),
                event.getTitle()
        );

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, feedbackFragment)
                .addToBackStack("feedback")
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}