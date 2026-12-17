package com.studymate.app.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.studymate.app.R;
import com.studymate.app.fragments.FocusFragment;
import com.studymate.app.fragments.HomeFragment;
import com.studymate.app.fragments.ProfileFragment;
import com.studymate.app.fragments.TasksFragment;
import com.studymate.app.utils.PrefsManager;

// Main screen: hosts 4 bottom-nav fragments
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private static final String KEY_TAB = "selected_tab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dark mode BEFORE super.onCreate so theme applies correctly
        PrefsManager prefs = new PrefsManager(this);
        AppCompatDelegate.setDefaultNightMode(
                prefs.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        // Restore selected tab on rotation or theme recreate
        int selectedId = R.id.nav_home;
        if (savedInstanceState != null) {
            selectedId = savedInstanceState.getInt(KEY_TAB, R.id.nav_home);
        } else if (getIntent().hasExtra("selectedTab")) {
            selectedId = getIntent().getIntExtra("selectedTab", R.id.nav_home);
        }

        // Get userName for HomeFragment
        String userName = getIntent().getStringExtra("userName");
        if (userName == null || userName.isEmpty()) userName = prefs.getUserName();

        // Load initial fragment only on first create
        if (savedInstanceState == null) {
            loadFragmentForId(selectedId, userName);
        }

        final String finalUserName = userName;
        final int finalSelectedId = selectedId;
        bottomNav.setSelectedItemId(finalSelectedId);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            loadFragmentForId(id, finalUserName);
            return true;
        });
    }

    // Build and load the correct fragment for a nav item id
    private void loadFragmentForId(int id, String userName) {
        Fragment frag;
        if (id == R.id.nav_home) {
            HomeFragment home = new HomeFragment();
            Bundle args = new Bundle();
            args.putString("userName", userName != null ? userName : "");
            home.setArguments(args);
            frag = home;
        } else if (id == R.id.nav_tasks) {
            frag = new TasksFragment();
        } else if (id == R.id.nav_focus) {
            frag = new FocusFragment();
        } else {
            frag = new ProfileFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, frag)
                .commit();
    }

    // Public helpers for fragments to switch tabs
    public void openFocusTab()  { bottomNav.setSelectedItemId(R.id.nav_focus); }
    public void openTasksTab()  { bottomNav.setSelectedItemId(R.id.nav_tasks); }

    // Save selected tab across recreate
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, bottomNav.getSelectedItemId());
    }

    // Back press: go to Home or exit
    @Override
    public void onBackPressed() {
        if (bottomNav.getSelectedItemId() != R.id.nav_home) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        } else {
            super.onBackPressed();
        }
    }
}
