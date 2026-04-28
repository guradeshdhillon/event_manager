package com.svcet.campus.ui.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.svcet.campus.R;
import com.svcet.campus.databinding.ActivitySplashBinding;
import com.svcet.campus.repository.DataManager;

/**
 * Splash screen — initializes data, then routes to correct screen.
 *
 * OOP Concept: Class, File Handling (DataManager init),
 *              Exception Handling (handled inside DataManager)
 */
public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Step 1: Initialize DataManager — seeds JSON files if first launch
        DataManager dataManager = DataManager.getInstance(this);
        dataManager.initializeIfFirstLaunch();
        // In SplashActivity.onCreate(), after initializeIfFirstLaunch():
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // Show storage error toast if any file was corrupted
            if (dataManager.wasStorageErrorOccurred()) {
                Toast.makeText(this,
                        getString(R.string.error_storage),
                        Toast.LENGTH_LONG).show();
                dataManager.clearStorageError();
            }

            if (dataManager.getCurrentUser() != null) {
                startActivity(new Intent(this, MainActivity.class));
            } else {
                startActivity(new Intent(this, AuthActivity.class));
            }
            finish();

        }, 1500);
        // Step 2: After 1.5s delay, route based on saved session
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            if (dataManager.getCurrentUser() != null) {
                // Session exists → go directly to main screen
                startActivity(new Intent(this, MainActivity.class));
            } else {
                // No session → show login screen
                startActivity(new Intent(this, AuthActivity.class));
            }

            finish(); // Remove splash from back stack

        }, 1500);
    }
}