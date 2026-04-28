package com.svcet.campus.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.R;
import com.svcet.campus.databinding.FragmentRegisterBinding;
import com.svcet.campus.exceptions.FileStorageException;
import com.svcet.campus.model.Organizer;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.utils.ValidationUtils;

import java.util.List;
import java.util.UUID;

/**
 * Registration screen fragment.
 *
 * Dynamically shows/hides fields based on selected role.
 * Creates a Student or Organizer object (demonstrating Inheritance + Polymorphism)
 * and persists it via DataManager.
 *
 * OOP Concepts: Inheritance (Student/Organizer creation),
 *               Polymorphism (User reference holds Student or Organizer),
 *               Exception Handling (FileStorageException),
 *               File Handling (users.json write via DataManager)
 */
public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private DataManager dataManager;

    // Tracks which role is currently selected
    private String selectedRole = User.ROLE_STUDENT;

    public RegisterFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager = DataManager.getInstance(requireContext());

        // ── Role Toggle Listener ───────────────────────────────────────
        binding.toggleRole.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return; // ignore uncheck events

            if (checkedId == R.id.btn_role_student) {
                selectedRole = User.ROLE_STUDENT;
                binding.layoutStudentFields.setVisibility(View.VISIBLE);
                binding.layoutOrganizerFields.setVisibility(View.GONE);
            } else if (checkedId == R.id.btn_role_organizer) {
                selectedRole = User.ROLE_ORGANIZER;
                binding.layoutStudentFields.setVisibility(View.GONE);
                binding.layoutOrganizerFields.setVisibility(View.VISIBLE);
            }
        });

        // ── Register Button ────────────────────────────────────────────
        binding.btnRegister.setOnClickListener(v -> attemptRegister());

        // ── Back to Login ──────────────────────────────────────────────
        binding.tvGoLogin.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    /**
     * Validates all fields and creates the correct User subclass.
     *
     * OOP Concept: Polymorphism — User variable holds either
     *              a Student or Organizer object at runtime.
     */
    private void attemptRegister() {

        // ── Read common fields ─────────────────────────────────────────
        String name     = getText(binding.etName);
        String email    = getText(binding.etEmail);
        String password = getText(binding.etPassword);

        // ── Common validation ──────────────────────────────────────────
        boolean hasError = false;

        if (!ValidationUtils.isValidName(name)) {
            binding.tilName.setError("Enter a valid full name (letters only)");
            hasError = true;
        } else {
            binding.tilName.setError(null);
        }

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            hasError = true;
        } else {
            binding.tilEmail.setError(null);
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            hasError = true;
        } else {
            binding.tilPassword.setError(null);
        }

        // ── Check email uniqueness ─────────────────────────────────────
        if (dataManager.getUserByEmail(email) != null) {
            binding.tilEmail.setError("An account with this email already exists");
            hasError = true;
        }

        if (hasError) return;

        // ── Build the correct User subclass based on role ──────────────
        // This is POLYMORPHISM: 'newUser' is of type User but holds
        // either a Student or Organizer object at runtime.
        User newUser = null;

        if (selectedRole.equals(User.ROLE_STUDENT)) {
            newUser = buildStudentUser(name, email, password);
            if (newUser == null) return; // student validation failed

        } else if (selectedRole.equals(User.ROLE_ORGANIZER)) {
            newUser = buildOrganizerUser(name, email, password);
            if (newUser == null) return; // organizer validation failed
        }

        if (newUser == null) return;

        // ── Save to users.json via DataManager ─────────────────────────
        try {
            dataManager.saveUser(newUser);
            // Also save as current session so user is immediately logged in
            dataManager.saveCurrentUser(newUser);

            Toast.makeText(requireContext(),
                    "Account created! Welcome, " + newUser.getName() + "!",
                    Toast.LENGTH_SHORT).show();

            // Navigate to MainActivity
            requireActivity().startActivity(
                    new android.content.Intent(requireActivity(),
                            com.svcet.campus.ui.activities.MainActivity.class)
                            .setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                    | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
            );

        } catch (FileStorageException e) {
            Toast.makeText(requireContext(),
                    "Registration failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Builds and returns a Student object after validating student-specific fields.
     * Returns null if validation fails (errors already set on TextInputLayouts).
     *
     * OOP Concept: Inheritance — creates a Student (subclass of User)
     */
    private Student buildStudentUser(String name, String email, String password) {

        String rollNo   = getText(binding.etRollNo);
        String yearStr  = getText(binding.etYear);
        String semStr   = getText(binding.etSemester);

        boolean hasError = false;

        // Roll number must be unique
        if (!ValidationUtils.isValidRollNumber(rollNo)) {
            binding.tilRollNo.setError("Enter a valid roll number (min 5 alphanumeric chars)");
            hasError = true;
        } else {
            // Check roll number uniqueness across existing students
            List<com.svcet.campus.model.User> users = dataManager.getAllUsers();
            for (com.svcet.campus.model.User u : users) {
                if (u instanceof Student) {
                    if (((Student) u).getRollNo().equalsIgnoreCase(rollNo)) {
                        binding.tilRollNo.setError("This roll number is already registered");
                        hasError = true;
                        break;
                    }
                }
            }
            if (!hasError) binding.tilRollNo.setError(null);
        }

        int year = 0, semester = 0;
        try {
            year = Integer.parseInt(yearStr);
            if (year < 1 || year > 4) {
                binding.tilYear.setError("Year must be 1–4");
                hasError = true;
            } else {
                binding.tilYear.setError(null);
            }
        } catch (NumberFormatException e) {
            binding.tilYear.setError("Enter a valid year");
            hasError = true;
        }

        try {
            semester = Integer.parseInt(semStr);
            if (semester < 1 || semester > 8) {
                binding.tilSemester.setError("Semester must be 1–8");
                hasError = true;
            } else {
                binding.tilSemester.setError(null);
            }
        } catch (NumberFormatException e) {
            binding.tilSemester.setError("Enter a valid semester");
            hasError = true;
        }

        if (hasError) return null;

        // All valid — construct Student using parameterized constructor
        return new Student(
                UUID.randomUUID().toString(), // unique ID
                name,
                email,
                password,
                rollNo.toUpperCase(),
                year,
                semester
        );
    }

    /**
     * Builds and returns an Organizer object after validating
     * organizer-specific fields.
     *
     * OOP Concept: Inheritance — creates an Organizer (subclass of User)
     */
    private Organizer buildOrganizerUser(String name, String email, String password) {

        String department = getText(binding.etDepartment);
        String phone      = getText(binding.etPhone);

        boolean hasError = false;

        if (ValidationUtils.isEmpty(department)) {
            binding.tilDepartment.setError("Department cannot be empty");
            hasError = true;
        } else {
            binding.tilDepartment.setError(null);
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError("Enter a valid 10-digit phone number");
            hasError = true;
        } else {
            binding.tilPhone.setError(null);
        }

        if (hasError) return null;

        // All valid — construct Organizer using parameterized constructor
        return new Organizer(
                UUID.randomUUID().toString(),
                name,
                email,
                password,
                department,
                phone
        );
    }

    /**
     * Safe helper to extract trimmed text from an EditText.
     * Returns empty string if null.
     */
    private String getText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}