package com.svcet.campus.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentLoginBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.ui.activities.MainActivity;
import com.svcet.campus.utils.ValidationUtils;

/**
 * Login screen fragment.
 *
 * Validates user credentials against stored users.json,
 * saves a session via DataManager, and routes to MainActivity.
 *
 * OOP Concepts: Fragment (Class), File Handling (session write),
 *               Exception Handling, Encapsulation, Inheritance (User subclass)
 */
public class LoginFragment extends Fragment {

    // ViewBinding — auto-generated from fragment_login.xml
    private FragmentLoginBinding binding;
    private DataManager dataManager;

    // Required empty public constructor for Fragment
    public LoginFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate using ViewBinding
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // ── Login Button Click ─────────────────────────────────────────
        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        // ── Navigate to Register ───────────────────────────────────────
        binding.tvGoRegister.setOnClickListener(v -> openRegisterScreen());
    }

    /**
     * Validates fields then attempts to log in the user.
     *
     * OOP Concept: Exception Handling — try-catch for FileStorageException
     */
    private void attemptLogin() {

        // Read input values
        String email    = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null
                ? binding.etPassword.getText().toString().trim() : "";

        // ── Client-side Validation ─────────────────────────────────────
        boolean hasError = false;

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            hasError = true;
        } else {
            binding.tilEmail.setError(null);
        }

        if (ValidationUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password cannot be empty");
            hasError = true;
        } else {
            binding.tilPassword.setError(null);
        }

        if (hasError) return;

        // ── Check credentials against stored users ─────────────────────
        User user = dataManager.getUserByEmail(email);

        if (user == null) {
            binding.tilEmail.setError("No account found with this email");
            return;
        }

        if (!user.getPassword().equals(password)) {
            binding.tilPassword.setError("Incorrect password");
            return;
        }

        // ── Credentials valid — save session ───────────────────────────
        try {
            dataManager.saveCurrentUser(user);
            navigateToMain();

        } catch (FileStorageException e) {
            // Session file write failed — show error but still navigate
            Toast.makeText(requireContext(),
                    "Warning: Session could not be saved. " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            navigateToMain(); // still allow login
        }
    }

    /**
     * Routes to MainActivity (host for all post-login fragments).
     */
    private void navigateToMain() {
        Toast.makeText(requireContext(), "Welcome back!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(requireActivity(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * Replaces this fragment with RegisterFragment inside AuthActivity.
     */
    private void openRegisterScreen() {
        FragmentTransaction ft = requireActivity()
                .getSupportFragmentManager()
                .beginTransaction();
        ft.replace(R.id.auth_fragment_container, new RegisterFragment());
        ft.addToBackStack(null);
        ft.commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // avoid memory leaks
    }
}