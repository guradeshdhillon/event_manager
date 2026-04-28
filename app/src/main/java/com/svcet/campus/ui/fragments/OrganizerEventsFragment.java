package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentOrganizerEventsBinding;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows all events created by the currently logged-in Organizer.
 *
 * Demonstrates:
 * - RecyclerView with EventAdapter (polymorphic binding)
 * - Loading only the organizer's own events (filtered by organizerId)
 * - Empty state handling
 *
 * OOP Concepts: Polymorphism (EventAdapter handles all Event subtypes),
 *               Encapsulation, Classes & Objects, File Handling (via DataManager)
 */
public class OrganizerEventsFragment extends Fragment
        implements EventAdapter.OnEventClickListener {

    private FragmentOrganizerEventsBinding binding;
    private DataManager dataManager;
    private EventAdapter adapter;

    public OrganizerEventsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrganizerEventsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // Setup RecyclerView
        binding.rvOrganizerEvents.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        adapter = new EventAdapter(new ArrayList<>(), this);
        binding.rvOrganizerEvents.setAdapter(adapter);
    }

    /**
     * Called every time the fragment becomes visible.
     * Refreshes the event list so newly created events appear immediately.
     */
    @Override
    public void onResume() {
        super.onResume();
        loadOrganizerEvents();
    }

    /**
     * Loads all events belonging to the current organizer.
     *
     * OOP Concept: Polymorphism — getAllEvents() returns a List<Event>
     * containing mixed subtypes; we filter by organizerId and display all
     * through a single adapter without caring about the exact subtype.
     */
    private void loadOrganizerEvents() {
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null) return;

        String organizerId = currentUser.getId();

        // Filter all events to find this organizer's events
        List<Event> allEvents       = dataManager.getAllEvents();
        List<Event> myEvents        = new ArrayList<>();

        for (Event e : allEvents) {
            if (organizerId.equals(e.getOrganizerId())) {
                e.refreshStatus(); // update status based on current time
                myEvents.add(e);
            }
        }

        // Update UI
        binding.tvEventCount.setText(myEvents.size() + " event"
                + (myEvents.size() == 1 ? "" : "s"));

        if (myEvents.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvOrganizerEvents.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvOrganizerEvents.setVisibility(View.VISIBLE);
            adapter.updateList(myEvents);
        }
    }

    /**
     * Called when an event card is tapped.
     *
     * OOP Concept: Polymorphism — 'event' parameter could be any subtype;
     * getTypeSpecificInfo() dispatches to the correct override at runtime.
     */
    // Replace the existing onEventClick method in OrganizerEventsFragment.java

    // In OrganizerEventsFragment.java
// Replace the entire onEventClick method:

    @Override
    public void onEventClick(Event event) {
        // Navigate to the full management screen for this event
        EventManagementFragment mgmtFragment =
                EventManagementFragment.newInstance(event.getId());

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, mgmtFragment)
                .addToBackStack("management")
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}