package com.svcet.campus.ui.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import com.svcet.campus.R;
import com.svcet.campus.databinding.ActivityAuthBinding;
import com.svcet.campus.ui.fragments.LoginFragment;

/**
 * AuthActivity hosts LoginFragment and RegisterFragment.
 * It is the entry point when no session is saved.
 *
 * On launch it always shows LoginFragment first.
 * RegisterFragment is swapped in when the user taps "Register".
 *
 * OOP Concept: Activity as a Class, ViewBinding, Fragment management
 */
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Show LoginFragment as the first screen
        // Only add it if activity is created fresh (not rotated)
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.auth_fragment_container, new LoginFragment())
                    .commit();
        }
    }
}