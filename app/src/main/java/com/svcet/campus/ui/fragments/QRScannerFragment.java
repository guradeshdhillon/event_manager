package com.svcet.campus.ui.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.svcet.campus.databinding.FragmentQrScannerBinding;
import com.svcet.campus.repository.CheckInManager;
import com.svcet.campus.repository.DataManager;

import java.util.List;

/**
 * QR Code scanner fragment for Organizer check-in.
 *
 * Uses ZXing's BarcodeView to scan student QR codes.
 * On a successful decode, passes result to CheckInManager.
 *
 * OOP Concepts:
 * - Exception Handling: camera permission denied case handled
 * - Encapsulation: scan result processing delegated to CheckInManager
 * - Classes & Objects: BarcodeCallback as anonymous inner class
 * - File Handling: check-in result saved via CheckInManager
 */
public class QRScannerFragment extends Fragment {

    private static final String ARG_EVENT_ID    = "scan_event_id";
    private static final String ARG_EVENT_TITLE = "scan_event_title";

    private FragmentQrScannerBinding binding;
    private CheckInManager checkInManager;

    private String eventId;
    private String eventTitle;

    // Prevent processing multiple scans simultaneously
    private boolean isProcessing = false;

    // ── Camera permission launcher ─────────────────────────────────────
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startScanning();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Camera permission required for QR scanning.",
                                    Toast.LENGTH_LONG).show();
                            requireActivity()
                                    .getSupportFragmentManager()
                                    .popBackStack();
                        }
                    });

    // ── Factory method ─────────────────────────────────────────────────
    public static QRScannerFragment newInstance(String eventId,
                                                String eventTitle) {
        QRScannerFragment fragment = new QRScannerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT_ID, eventId);
        args.putString(ARG_EVENT_TITLE, eventTitle);
        fragment.setArguments(args);
        return fragment;
    }

    public QRScannerFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentQrScannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DataManager dataManager = DataManager.getInstance(requireContext());
        checkInManager = new CheckInManager(dataManager);

        eventId    = getArguments() != null
                ? getArguments().getString(ARG_EVENT_ID)    : "";
        eventTitle = getArguments() != null
                ? getArguments().getString(ARG_EVENT_TITLE) : "Event";

        binding.tvScannerEvent.setText("Scanning for: " + eventTitle);

        // Cancel button
        binding.tvScannerBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        // Check/request camera permission
        checkCameraPermission();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Camera Permission
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Checks if CAMERA permission is granted.
     * Requests it if not — uses the modern ActivityResult API.
     *
     * OOP Concept: Exception Handling — permission denied handled gracefully
     */
    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startScanning();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scanner Setup
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Starts the ZXing BarcodeView scanner with a continuous callback.
     *
     * OOP Concept: Anonymous inner class implementing BarcodeCallback
     *              (similar to Interface implementation)
     */
    private void startScanning() {
        binding.barcodeView.decodeContinuous(new BarcodeCallback() {

            @Override
            public void barcodeResult(BarcodeResult result) {
                // Guard: skip if already handling a scan
                if (isProcessing || result.getText() == null) return;
                isProcessing = true;

                String scannedText = result.getText();

                // Pause scanner while processing
                binding.barcodeView.pause();

                // Process the scanned QR content
                processScannedResult(scannedText);
            }

            @Override
            public void possibleResultPoints(
                    List<com.google.zxing.ResultPoint> resultPoints) {
                // Optional: could draw targeting dots
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scan Result Processing
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Passes scanned QR content to CheckInManager and displays result.
     *
     * OOP Concept: Encapsulation — all check-in logic in CheckInManager,
     *              this fragment only handles UI feedback
     *
     * @param scannedContent the raw QR string from ZXing
     */
    private void processScannedResult(String scannedContent) {

        // Delegate to CheckInManager — returns a structured result object
        CheckInManager.CheckInResult result =
                checkInManager.processQRCheckIn(scannedContent, eventId);

        // Show result in the scan result TextView
        binding.tvScanResult.setText(result.getMessage());

        // Color the message based on outcome
        switch (result.getStatus()) {
            case SUCCESS:
                binding.tvScanResult.setTextColor(
                        android.graphics.Color.parseColor("#81C784")); // green
                break;
            case ALREADY_CHECKED_IN:
                binding.tvScanResult.setTextColor(
                        android.graphics.Color.parseColor("#FFD54F")); // amber
                break;
            default:
                binding.tvScanResult.setTextColor(
                        android.graphics.Color.parseColor("#EF9A9A")); // red
                break;
        }

        // Show Toast for immediate feedback
        Toast.makeText(requireContext(),
                result.getMessage(), Toast.LENGTH_SHORT).show();

        // Resume scanning after 2 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            isProcessing = false;
            binding.tvScanResult.setText(
                    "Ready to scan next student...");
            binding.tvScanResult.setTextColor(
                    android.graphics.Color.WHITE);
            if (binding.barcodeView != null) {
                binding.barcodeView.resume();
            }
        }, 2000);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Lifecycle — pause/resume scanner with fragment
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public void onResume() {
        super.onResume();
        // Only resume if permission was already granted
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            binding.barcodeView.resume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        binding.barcodeView.pause(); // release camera when not visible
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}