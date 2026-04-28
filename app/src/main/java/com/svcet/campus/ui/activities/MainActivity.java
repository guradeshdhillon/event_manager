package com.svcet.campus.ui.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.widget.Toast;

import com.svcet.campus.R;
import com.svcet.campus.databinding.ActivityMainBinding;
import com.svcet.campus.model.User;
import com.svcet.campus.repository.DataManager;
import com.svcet.campus.ui.fragments.CreateEventFragment;
import com.svcet.campus.ui.fragments.HomeFragment;
import com.svcet.campus.ui.fragments.OrganizerEventsFragment;
import com.svcet.campus.ui.fragments.ProfileFragment;
import com.svcet.campus.ui.fragments.ReportFragment;
import com.svcet.campus.ui.fragments.StudentEventsFragment;

/**
 * Host activity for all post-login screens.
 *
 * Wires up role-based BottomNavigationView to Fragment navigation.
 * All screens live as Fragments inside this single Activity.
 *
 * OOP Concepts:
 * - Polymorphism: different nav menus + fragments per user role
 * - Encapsulation: navigation logic contained here
 * - Classes & Objects: Fragment instances created on demand
 * - Inheritance: all Fragments extend Fragment
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DataManager dataManager;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding     = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dataManager  = DataManager.getInstance(this);
        User current = dataManager.getCurrentUser();

        if (current == null) {
            Toast.makeText(this,
                    "Session expired. Please login again.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userRole = current.getRole();
        setupNavigation();
    }

    /**
     * Sets up BottomNavigationView based on user role.
     * Student and Organizer get different menus and default fragments.
     *
     * OOP Concept: Polymorphism — role-based routing
     */
    private void setupNavigation() {
        if (User.ROLE_ORGANIZER.equals(userRole)) {
            setupOrganizerNav();
        } else {
            setupStudentNav();
        }
    }

    private void setupOrganizerNav() {
        binding.bottomNav.inflateMenu(R.menu.bottom_nav_organizer);
        loadFragment(new OrganizerEventsFragment());

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_my_events) {
                loadFragment(new OrganizerEventsFragment());
            } else if (id == R.id.nav_create) {
                loadFragment(new CreateEventFragment());
            } else if (id == R.id.nav_reports) {
                loadFragment(new ReportFragment());
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
            }
            return true;
        });
    }

    private void setupStudentNav() {
        binding.bottomNav.inflateMenu(R.menu.bottom_nav_student);
        loadFragment(new HomeFragment());

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
            } else if (id == R.id.nav_my_events) {
                loadFragment(new StudentEventsFragment());
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
            }
            return true;
        });
    }

    /**
     * Replaces the fragment container with the given fragment.
     * Clears the back stack when switching top-level tabs so
     * the back button doesn't navigate between tabs unexpectedly.
     *
     * @param fragment the Fragment to load
     */
    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .popBackStack(null,
                        androidx.fragment.app.FragmentManager
                                .POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, fragment)
                .commit();
    }

    /**
     * Pushes a fragment onto the back stack.
     * Used for detail screens (event detail, QR, feedback) so
     * the back button returns to the previous screen.
     *
     * @param fragment the Fragment to push
     * @param tag      back stack tag for this transaction
     */
    public void pushFragment(Fragment fragment, String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, fragment)
                .addToBackStack(tag)
                .commit();
    }
}