package com.studymate.app.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.studymate.app.R;
import com.studymate.app.fragments.FocusFragment;
import com.studymate.app.fragments.HomeFragment;
import com.studymate.app.fragments.ProfileFragment;
import com.studymate.app.fragments.TasksFragment;

// Main screen: hosts the 4 bottom-nav fragments
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private static final String KEY_TAB = "selected_tab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        // Get userName passed from Login / Splash
        String userName = getIntent().getStringExtra("userName");

        // Restore selected tab on rotation, default to Home
        int selectedId = R.id.nav_home;
        if (savedInstanceState != null) {
            selectedId = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);
        }

        // Load the correct fragment without re-creating on rotation
        if (savedInstanceState == null) {
            loadFragment(buildHomeFragment(userName));
        }
        bottomNav.setSelectedItemId(selectedId);

        // Switch fragment on tab tap
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment frag;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                frag = buildHomeFragment(userName);
            } else if (id == R.id.nav_tasks) {
                frag = new TasksFragment();
            } else if (id == R.id.nav_focus) {
                frag = new FocusFragment();
            } else if (id == R.id.nav_profile) {
                frag = new ProfileFragment();
            } else {
                return false;
            }

            loadFragment(frag);
            return true;
        });
    }

    // Build HomeFragment and pass the user's name
    private HomeFragment buildHomeFragment(String userName) {
        HomeFragment home = new HomeFragment();
        Bundle args = new Bundle();
        args.putString("userName", userName != null ? userName : "");
        home.setArguments(args);
        return home;
    }

    // Replace the fragment container with the given fragment
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Save the currently selected tab so rotation restores it
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, bottomNav.getSelectedItemId());
    }

    // Let HomeFragment open the Focus tab
    public void openFocusTab() {
        bottomNav.setSelectedItemId(R.id.nav_focus);
    }

    // Let HomeFragment open the Tasks tab
    public void openTasksTab() {
        bottomNav.setSelectedItemId(R.id.nav_tasks);
    }

    // Back button: if not on Home go to Home, else exit
    @Override
    public void onBackPressed() {
        if (bottomNav.getSelectedItemId() != R.id.nav_home) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        } else {
            super.onBackPressed();
        }
    }
}
