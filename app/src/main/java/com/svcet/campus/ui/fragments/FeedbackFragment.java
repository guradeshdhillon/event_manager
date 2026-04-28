package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.databinding.FragmentFeedbackBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Feedback;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;

import java.util.Arrays;
import java.util.List;

/**
 * Post-event feedback form for students.
 *
 * Students rate the event 1–5 stars and write a comment.
 * Feedback is saved to feedback.json via DataManager.
 *
 * OOP Concepts:
 * - Classes & Objects: Feedback object created with constructor
 * - Constructors: Feedback parameterized constructor used
 * - Exception Handling: FileStorageException caught on save
 * - File Handling: feedback.json written via DataManager
 * - Encapsulation: star rating state managed internally
 */
public class FeedbackFragment extends Fragment {

    private static final String ARG_EVENT_ID    = "fb_event_id";
    private static final String ARG_EVENT_TITLE = "fb_event_title";

    private FragmentFeedbackBinding binding;
    private DataManager dataManager;

    private String eventId;
    private String eventTitle;
    private int selectedRating = 0; // 0 = no rating selected yet

    // ── Factory method ─────────────────────────────────────────────────
    public static FeedbackFragment newInstance(String eventId,
                                               String eventTitle) {
        FeedbackFragment fragment = new FeedbackFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        args.putString(ARG_EVENT_TITLE, eventTitle);
        fragment.setArguments(args);
        return fragment;
    }

    public FeedbackFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFeedbackBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // Extract arguments
        eventId    = getArguments() != null
                ? getArguments().getString(ARG_EVENT_ID)    : "";
        eventTitle = getArguments() != null
                ? getArguments().getString(ARG_EVENT_TITLE) : "Event";

        // Show event name in header
        binding.tvFeedbackEventName.setText(eventTitle);

        // Check if feedback already submitted
        User currentUser = dataManager.getCurrentUser();
        if (currentUser != null
                && dataManager.hasFeedback(currentUser.getId(), eventId)) {
            showAlreadySubmitted();
            return;
        }

        setupStarRating();
        setupSubmitButton();

        // Back button
        binding.tvBackFeedback.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    // ─────────────────────────────────────────────────────────────────────
    // Star Rating Setup
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Wires up the 5 star TextViews as an interactive rating selector.
     * Tapping star N fills stars 1..N and empties N+1..5.
     *
     * OOP Concept: Encapsulation — star state managed through
     *              selectedRating field + updateStarDisplay()
     */
    private void setupStarRating() {
        List<TextView> stars = Arrays.asList(
                binding.star1, binding.star2, binding.star3,
                binding.star4, binding.star5);

        for (int i = 0; i < stars.size(); i++) {
            final int starValue = i + 1; // stars are 1-indexed
            stars.get(i).setOnClickListener(v -> {
                selectedRating = starValue;
                updateStarDisplay(stars, selectedRating);
                updateRatingLabel(selectedRating);
            });
        }
    }

    /**
     * Updates star display: filled (★) for 1..rating, empty (☆) for rest.
     *
     * @param stars       the list of star TextViews
     * @param rating      the currently selected rating (1–5)
     */
    private void updateStarDisplay(List<TextView> stars, int rating) {
        for (int i = 0; i < stars.size(); i++) {
            // ★ for selected, ☆ for unselected
            stars.get(i).setText(i < rating ? "★" : "☆");
        }
    }

    /**
     * Updates the text label below the stars based on rating value.
     *
     * @param rating the selected star rating
     */
    private void updateRatingLabel(int rating) {
        String[] labels = {
                "",               // 0 — no selection
                "😞 Poor",        // 1
                "😐 Fair",        // 2
                "🙂 Good",        // 3
                "😊 Very Good",   // 4
                "🤩 Excellent!"   // 5
        };
        binding.tvRatingLabel.setText(
                rating >= 0 && rating <= 5 ? labels[rating] : "");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Feedback Submission
    // ─────────────────────────────────────────────────────────────────────

    private void setupSubmitButton() {
        binding.btnSubmitFeedback.setOnClickListener(v -> submitFeedback());
    }

    /**
     * Validates inputs and saves feedback.
     *
     * OOP Concepts:
     * - Constructors: Feedback parameterized constructor called
     * - Exception Handling: FileStorageException caught
     * - File Handling: feedback.json written via DataManager
     */
    private void submitFeedback() {

        // ── Validate rating ────────────────────────────────────────────
        if (selectedRating == 0) {
            Toast.makeText(requireContext(),
                    "Please select a star rating before submitting.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Read comment ───────────────────────────────────────────────
        String comment = "";
        if (binding.etComment.getText() != null) {
            comment = binding.etComment.getText().toString().trim();
        }

        // Comment is optional — allow empty
        if (comment.isEmpty()) {
            comment = "No comment provided.";
        }

        // ── Get current user ───────────────────────────────────────────
        User currentUser = dataManager.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(requireContext(),
                    "Session error. Please login again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Build Feedback object using parameterized constructor ──────
        // OOP Concept: Constructors — parameterized constructor of Feedback
        Feedback feedback = new Feedback(
                eventId,
                currentUser.getId(),
                selectedRating,   // clamped 1–5 inside constructor
                comment
        );

        // ── Save to feedback.json via DataManager ──────────────────────
        // OOP Concept: File Handling + Exception Handling
        try {
            dataManager.saveFeedback(feedback);

            Toast.makeText(requireContext(),
                    "✅ Thank you for your feedback!",
                    Toast.LENGTH_SHORT).show();

            // Navigate back after successful submission
            requireActivity().getSupportFragmentManager().popBackStack();

        } catch (FileStorageException e) {
            // CHECKED EXCEPTION — disk write failed
            Toast.makeText(requireContext(),
                    "Could not save feedback: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Shows a "already submitted" state — disables the form.
     * Called when hasFeedback() returns true for this student + event.
     *
     * OOP Concept: Encapsulation — state check before UI setup
     */
    private void showAlreadySubmitted() {
        binding.btnSubmitFeedback.setEnabled(false);
        binding.btnSubmitFeedback.setText("Feedback Already Submitted ✓");
        binding.btnSubmitFeedback.setAlpha(0.6f);
        binding.tilComment.setEnabled(false);

        Toast.makeText(requireContext(),
                "You have already submitted feedback for this event.",
                Toast.LENGTH_SHORT).show();

        // Still allow back navigation
        binding.tvBackFeedback.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}