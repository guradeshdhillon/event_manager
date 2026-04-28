package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.databinding.FragmentReportBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.utils.ReportGenerator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Report generation screen for Organizers.
 *
 * Allows selecting one of their events and generating
 * either a TXT or CSV attendance report.
 *
 * OOP Concepts:
 * - File Handling: ReportGenerator writes .txt and .csv files
 * - Exception Handling: FileStorageException caught with user feedback
 * - Polymorphism: event.getEventType() used in spinner display
 * - Encapsulation: report logic in ReportGenerator utility class
 */
public class ReportFragment extends Fragment {

    private FragmentReportBinding binding;
    private DataManager dataManager;

    // List of organizer's own events (for the spinner)
    private List<Event> myEvents = new ArrayList<>();

    // Currently selected event
    private Event selectedEvent = null;

    public ReportFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReportBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        loadOrganizerEvents();
        setupSpinner();
        setupButtons();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Data Loading
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Loads events belonging to the current organizer into myEvents list.
     *
     * OOP Concept: Polymorphism — List<Event> holds mixed subtypes
     */
    private void loadOrganizerEvents() {
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null) return;

        myEvents.clear();
        for (Event e : dataManager.getAllEvents()) {
            if (currentUser.getId().equals(e.getOrganizerId())) {
                myEvents.add(e);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Spinner Setup
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Populates the event Spinner with organizer's event titles.
     * Selecting an event updates the preview card.
     *
     * OOP Concept: Polymorphism — event.getEventType() called per item
     */
    private void setupSpinner() {

        if (myEvents.isEmpty()) {
            Toast.makeText(requireContext(),
                    "No events found. Create events first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Build display labels: "Type: Title"
        List<String> labels = new ArrayList<>();
        for (Event e : myEvents) {
            // POLYMORPHIC CALL — getEventType() dispatches to subclass
            labels.add(e.getEventType() + ": " + e.getTitle());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                labels);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerEvents.setAdapter(adapter);

        binding.spinnerEvents.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view, int position, long id) {
                        selectedEvent = myEvents.get(position);
                        updatePreviewCard(selectedEvent);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        selectedEvent = null;
                        binding.cardEventPreview.setVisibility(View.GONE);
                    }
                });

        // Select first item by default
        if (!myEvents.isEmpty()) {
            selectedEvent = myEvents.get(0);
            updatePreviewCard(selectedEvent);
        }
    }

    /**
     * Updates the event preview card when a spinner selection changes.
     */
    private void updatePreviewCard(Event event) {
        binding.cardEventPreview.setVisibility(View.VISIBLE);
        binding.tvPreviewTitle.setText(event.getTitle());

        int regCount = dataManager
                .getRegistrationsForEvent(event.getId()).size();
        int attCount = 0;
        for (com.svcet.campus.model.Registration r :
                dataManager.getRegistrationsForEvent(event.getId())) {
            if (r.isAttended()) attCount++;
        }

        binding.tvPreviewStats.setText(
                "Registered: " + regCount
                        + "  |  Attended: " + attCount
                        + "  |  Status: " + event.getStatus());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Report Generation
    // ─────────────────────────────────────────────────────────────────────

    private void setupButtons() {
        binding.btnGenerateTxt.setOnClickListener(v -> generateTxt());
        binding.btnGenerateCsv.setOnClickListener(v -> generateCsv());
    }

    /**
     * Generates a TXT report for the selected event.
     *
     * OOP Concept: Exception Handling — FileStorageException caught;
     *              File Handling — ReportGenerator writes .txt file
     */
    private void generateTxt() {
        if (selectedEvent == null) {
            Toast.makeText(requireContext(),
                    "Please select an event first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File report = ReportGenerator.generateTxtReport(
                    requireContext(), selectedEvent, dataManager);

            showReportResult(report.getAbsolutePath());
            Toast.makeText(requireContext(),
                    "✅ TXT report saved!", Toast.LENGTH_SHORT).show();

        } catch (FileStorageException e) {
            Toast.makeText(requireContext(),
                    "❌ Report failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Generates a CSV report for the selected event.
     *
     * OOP Concept: Exception Handling — FileStorageException caught;
     *              File Handling — ReportGenerator writes .csv file
     */
    private void generateCsv() {
        if (selectedEvent == null) {
            Toast.makeText(requireContext(),
                    "Please select an event first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File report = ReportGenerator.generateCsvReport(
                    requireContext(), selectedEvent, dataManager);

            showReportResult(report.getAbsolutePath());
            Toast.makeText(requireContext(),
                    "✅ CSV report saved!", Toast.LENGTH_SHORT).show();

        } catch (FileStorageException e) {
            Toast.makeText(requireContext(),
                    "❌ Report failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Shows the result card with the saved file path.
     *
     * @param path absolute path of the generated report file
     */
    private void showReportResult(String path) {
        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvReportPath.setText("Saved to:\n" + path);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}