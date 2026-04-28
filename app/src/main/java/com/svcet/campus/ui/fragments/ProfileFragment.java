package com.svcet.campus.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.svcet.campus.databinding.FragmentProfileBinding;
import com.svcet.campus.model.Organizer;
import com.svcet.campus.model.Registration;
import com.svcet.campus.model.Student;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.ui.activities.AuthActivity;

import java.util.List;

/**
 * Profile screen — displays user details and stats, handles logout.
 *
 * OOP Concepts:
 * - Polymorphism: getRoleDisplayName() dispatches to Student or Organizer
 * - Inheritance: User downcast to Student/Organizer for role-specific fields
 * - Encapsulation: role-based UI logic in populateForStudent/Organizer()
 * - File Handling: session cleared on logout via DataManager
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private DataManager dataManager;

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataManager      = DataManager.getInstance(requireContext());
        User currentUser = dataManager.getCurrentUser();

        if (currentUser == null) return;

        // ── Common fields ──────────────────────────────────────────────
        // First letter of name as avatar
        binding.tvAvatar.setText(
                String.valueOf(currentUser.getName().charAt(0))
                        .toUpperCase());
        binding.tvProfileName.setText(currentUser.getName());
        binding.tvProfileEmail.setText(currentUser.getEmail());

        // POLYMORPHIC CALL — dispatches to Student or Organizer at runtime
        binding.tvProfileRole.setText(currentUser.getRoleDisplayName());

        // ── Role-specific fields ───────────────────────────────────────
        if (User.ROLE_STUDENT.equals(currentUser.getRole())) {
            populateStudentProfile((Student) currentUser);
        } else {
            populateOrganizerProfile((Organizer) currentUser);
        }

        // ── Logout ─────────────────────────────────────────────────────
        binding.btnLogout.setOnClickListener(v -> logout());
    }

    /**
     * Populates student-specific rows and stats.
     *
     * OOP Concept: Inheritance — Student subclass fields accessed
     */
    private void populateStudentProfile(Student student) {

        // Show student rows, hide organizer rows
        binding.rowRollNo.setVisibility(View.VISIBLE);
        binding.rowYearSem.setVisibility(View.VISIBLE);
        binding.rowDepartment.setVisibility(View.GONE);
        binding.rowPhone.setVisibility(View.GONE);

        binding.tvRollNo.setText(student.getRollNo());
        binding.tvYearSem.setText(
                "Year " + student.getYear()
                        + " / Sem " + student.getSemester());

        // Stats: registrations + attended count
        List<Registration> regs =
                dataManager.getRegistrationsForStudent(student.getId());
        int attended = 0;
        for (Registration r : regs) {
            if (r.isAttended()) attended++;
        }

        binding.tvStatCount.setText(String.valueOf(regs.size()));
        binding.tvStatLabel.setText("Registered");
        binding.tvStat2Count.setText(String.valueOf(attended));
        binding.tvStat2Label.setText("Attended");
    }

    /**
     * Populates organizer-specific rows and stats.
     *
     * OOP Concept: Inheritance — Organizer subclass fields accessed
     */
    private void populateOrganizerProfile(Organizer organizer) {

        // Show organizer rows, hide student rows
        binding.rowRollNo.setVisibility(View.GONE);
        binding.rowYearSem.setVisibility(View.GONE);
        binding.rowDepartment.setVisibility(View.VISIBLE);
        binding.rowPhone.setVisibility(View.VISIBLE);

        binding.tvDeptProfile.setText(organizer.getDepartment());
        binding.tvPhoneProfile.setText(organizer.getContactPhone());

        // Stats: events created + total registrations across their events
        long eventsCreated = dataManager.getAllEvents().stream()
                .filter(e -> organizer.getId().equals(e.getOrganizerId()))
                .count();
        long totalRegs = dataManager.getAllRegistrations().stream()
                .filter(r -> {
                    com.svcet.campus.model.Event ev =
                            dataManager.getEventById(r.getEventId());
                    return ev != null
                            && organizer.getId().equals(ev.getOrganizerId());
                })
                .count();

        binding.tvStatCount.setText(String.valueOf(eventsCreated));
        binding.tvStatLabel.setText("Events Created");
        binding.tvStat2Count.setText(String.valueOf(totalRegs));
        binding.tvStat2Label.setText("Total Registrations");
    }

    /**
     * Clears session and navigates back to AuthActivity.
     *
     * OOP Concept: File Handling — current_user.json deleted
     */
    private void logout() {
        dataManager.clearCurrentUser(); // deletes session file + clears cache
        startActivity(new Intent(requireActivity(), AuthActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}