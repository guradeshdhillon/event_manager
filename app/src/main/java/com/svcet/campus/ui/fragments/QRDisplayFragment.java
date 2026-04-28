package com.svcet.campus.ui.fragments;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.databinding.FragmentQrDisplayBinding;
import com.svcet.campus.model.Event;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.utils.QRUtils;

/**
 * Displays the student's personal QR code for a specific event.
 *
 * The QR encodes: "SVCET_CHECKIN:{rollNo}:{eventId}"
 * Organizer scans this during check-in (Phase 8).
 *
 * OOP Concepts:
 * - Exception Handling: QR generation failure handled gracefully
 * - Inheritance: User cast to Student to access rollNo
 * - Classes & Objects: Bitmap created and displayed
 * - File Handling: reads current user session from DataManager
 */
public class QRDisplayFragment extends Fragment {

    private static final String ARG_EVENT_ID    = "qr_event_id";
    private static final String ARG_EVENT_TITLE = "qr_event_title";

    private FragmentQrDisplayBinding binding;

    // ── Factory method ─────────────────────────────────────────────────
    /**
     * Creates QRDisplayFragment with event context bundled.
     *
     * @param eventId    the event this QR is for
     * @param eventTitle for display purposes
     * @return configured QRDisplayFragment
     */
    public static QRDisplayFragment newInstance(String eventId,
                                                String eventTitle) {
        QRDisplayFragment fragment = new QRDisplayFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        args.putString(ARG_EVENT_TITLE, eventTitle);
        fragment.setArguments(args);
        return fragment;
    }

    public QRDisplayFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentQrDisplayBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ── Extract arguments ──────────────────────────────────────────
        String eventId    = getArguments() != null
                ? getArguments().getString(ARG_EVENT_ID)    : "";
        String eventTitle = getArguments() != null
                ? getArguments().getString(ARG_EVENT_TITLE) : "Event";

        // ── Display event name in header ───────────────────────────────
        binding.tvQrEventName.setText(eventTitle);

        // ── Get current student's roll number ──────────────────────────
        DataManager dataManager = DataManager.getInstance(requireContext());
        User currentUser        = dataManager.getCurrentUser();

        // Verify this is a student (only students have roll numbers)
        // OOP Concept: Inheritance — User cast to Student subclass
        if (currentUser == null
                || !User.ROLE_STUDENT.equals(currentUser.getRole())) {
            Toast.makeText(requireContext(),
                    "QR code is only available for students.",
                    Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return;
        }

        // Safe downcast — we verified role is STUDENT above
        Student student = (Student) currentUser;
        String rollNo   = student.getRollNo();

        // ── Display roll number ────────────────────────────────────────
        binding.tvRollNumber.setText(rollNo);

        // ── Generate QR Code ───────────────────────────────────────────
        generateAndDisplayQR(rollNo, eventId);

        // ── Back button ────────────────────────────────────────────────
        binding.tvBackQr.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    /**
     * Generates the QR Bitmap and displays it in the ImageView.
     *
     * OOP Concept: Exception Handling — QRUtils.generateQRCode()
     * internally catches WriterException and returns null on failure.
     * We handle the null case here with a user-friendly message.
     *
     * @param rollNo  the student's roll number to encode
     * @param eventId the event ID to encode
     */
    private void generateAndDisplayQR(String rollNo, String eventId) {

        // Build the standardized QR content string
        String qrContent = QRUtils.buildQRContent(rollNo, eventId);

        // Generate QR Bitmap — returns null if ZXing fails
        Bitmap qrBitmap = QRUtils.generateQRCode(qrContent);

        if (qrBitmap != null) {
            // Success — display the QR code
            binding.ivQrCode.setImageBitmap(qrBitmap);
        } else {
            // Fallback — QR generation failed
            // Show a placeholder message instead of crashing
            binding.ivQrCode.setImageResource(
                    android.R.drawable.ic_menu_close_clear_cancel);
            Toast.makeText(requireContext(),
                    "QR generation failed. Show your roll number manually: "
                            + rollNo,
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}