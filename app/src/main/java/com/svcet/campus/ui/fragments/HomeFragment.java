package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentHomeBinding;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Student Home Feed — shows all available events with search + filter.
 *
 * OOP Concepts Demonstrated:
 * - Polymorphism: EventAdapter binds HackathonEvent/WorkshopEvent/
 *   GuestLectureEvent all as Event references
 * - File Handling: reads all_events.json via DataManager
 * - Encapsulation: filter logic encapsulated in applyFilters()
 * - Abstract Class: List<Event> holds all subtypes transparently
 */
public class HomeFragment extends Fragment
        implements EventAdapter.OnEventClickListener {

    private FragmentHomeBinding binding;
    private DataManager dataManager;
    private EventAdapter adapter;

    // Master list (never filtered — used to reset)
    private List<Event> allEvents = new ArrayList<>();

    public HomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // Personalized greeting
        User currentUser = dataManager.getCurrentUser();
        if (currentUser != null) {
            binding.tvGreeting.setText("Hello, "
                    + currentUser.getName().split(" ")[0] + " 👋");
        }

        // Setup RecyclerView
        binding.rvEvents.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        adapter = new EventAdapter(new ArrayList<>(), this);
        binding.rvEvents.setAdapter(adapter);

        setupSearchBar();
        setupFilterChips();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadEvents(); // refresh on every resume
    }

    // ─────────────────────────────────────────────────────────────────────
    // Data Loading
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Loads all events from DataManager, refreshes status,
     * and populates the RecyclerView.
     *
     * OOP Concept: File Handling (reads all_events.json via DataManager)
     *              Polymorphism (List<Event> holds mixed subtypes)
     */
    private void loadEvents() {
        allEvents = new ArrayList<>();

        // Load all events — returned list contains HackathonEvent,
        // WorkshopEvent, GuestLectureEvent all as Event references
        List<Event> raw = dataManager.getAllEvents();

        for (Event e : raw) {
            e.refreshStatus(); // update UPCOMING/ONGOING/COMPLETED based on time
            // Show all non-cancelled events in the home feed
            if (!Event.STATUS_CANCELLED.equals(e.getStatus())) {
                allEvents.add(e);
            }
        }

        applyFilters(); // apply any active chips/search
    }

    // ─────────────────────────────────────────────────────────────────────
    // Search Bar
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Wires up the search bar to filter events by title or department
     * as the user types.
     */
    private void setupSearchBar() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Filter Chips
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Wires up all filter chips to re-run applyFilters() on toggle.
     */
    private void setupFilterChips() {
        binding.chipHackathon.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
        binding.chipWorkshop.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
        binding.chipLecture.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
        binding.chipCs.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
        binding.chipIt.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
        binding.chipEc.setOnCheckedChangeListener(
                (chip, checked) -> applyFilters());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Filter Logic
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Applies active search text and chip filters to allEvents,
     * then updates the RecyclerView.
     *
     * Filter rules:
     * - If NO type chips are checked → show all types
     * - If SOME type chips are checked → show only matching types
     * - If NO dept chips are checked → show all departments
     * - If SOME dept chips are checked → show only matching departments
     * - Search text filters by title OR department (case-insensitive)
     *
     * OOP Concept: Polymorphism — event.getEventType() dispatches at runtime
     *              to the correct subclass without any instanceof checks
     */
    private void applyFilters() {

        // Read search query
        String query = "";
        if (binding.etSearch.getText() != null) {
            query = binding.etSearch.getText().toString().trim().toLowerCase();
        }

        // Read which type chips are active
        boolean filterHackathon = binding.chipHackathon.isChecked();
        boolean filterWorkshop  = binding.chipWorkshop.isChecked();
        boolean filterLecture   = binding.chipLecture.isChecked();
        boolean anyTypeFilter   = filterHackathon || filterWorkshop || filterLecture;

        // Read which department chips are active
        boolean filterCS  = binding.chipCs.isChecked();
        boolean filterIT  = binding.chipIt.isChecked();
        boolean filterEC  = binding.chipEc.isChecked();
        boolean anyDeptFilter = filterCS || filterIT || filterEC;

        List<Event> filtered = new ArrayList<>();

        for (Event event : allEvents) {

            // ── Search filter ──────────────────────────────────────────
            if (!query.isEmpty()) {
                boolean matchesTitle = event.getTitle()
                        .toLowerCase().contains(query);
                boolean matchesDept  = event.getDepartment()
                        .toLowerCase().contains(query);
                if (!matchesTitle && !matchesDept) continue;
            }

            // ── Type filter ────────────────────────────────────────────
            // event.getEventType() is a POLYMORPHIC call — returns
            // "Hackathon", "Workshop", or "Guest Lecture" based on
            // the actual runtime subclass, no instanceof needed
            if (anyTypeFilter) {
                String type = event.getEventType(); // RUNTIME POLYMORPHISM
                boolean typeMatches =
                        (filterHackathon && "Hackathon".equals(type))
                                || (filterWorkshop  && "Workshop".equals(type))
                                || (filterLecture   && "Guest Lecture".equals(type));
                if (!typeMatches) continue;
            }

            // ── Department filter ──────────────────────────────────────
            if (anyDeptFilter) {
                String dept = event.getDepartment().toLowerCase();
                boolean deptMatches =
                        (filterCS && dept.contains("computer"))
                                || (filterIT && dept.contains("information"))
                                || (filterEC && dept.contains("electronic"));
                if (!deptMatches) continue;
            }

            filtered.add(event);
        }

        // Update RecyclerView
        updateRecyclerView(filtered);
    }

    /**
     * Pushes the filtered list to the adapter and manages empty state.
     *
     * @param filtered the filtered list of events to display
     */
    private void updateRecyclerView(List<Event> filtered) {
        if (filtered.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvEvents.setVisibility(View.GONE);

            // Customize empty message based on whether filters are active
            boolean hasFilters = !binding.etSearch.getText().toString().isEmpty()
                    || binding.chipHackathon.isChecked()
                    || binding.chipWorkshop.isChecked()
                    || binding.chipLecture.isChecked();

            binding.tvEmptyMessage.setText(
                    hasFilters ? "No events match your filters"
                            : "No upcoming events right now");
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvEvents.setVisibility(View.VISIBLE);
            adapter.updateList(filtered);
        }

        // Update result count label
        binding.tvResultsCount.setText(
                filtered.size() + " event" + (filtered.size() == 1 ? "" : "s") + " found");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Event Click — navigate to Detail screen
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Called by EventAdapter when a card is tapped.
     * Opens EventDetailFragment for the clicked event.
     *
     * OOP Concept: Polymorphism — 'event' is any Event subtype;
     *              EventDetailFragment receives it as Event reference
     */
    @Override
    public void onEventClick(Event event) {
        EventDetailFragment detailFragment =
                EventDetailFragment.newInstance(event.getId());

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, detailFragment)
                .addToBackStack("detail")
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}