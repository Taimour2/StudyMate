package com.studymate.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.studymate.app.R;
import com.studymate.app.activities.LoginActivity;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;

// Profile screen: user info, settings, stats, logout
public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail, tvMemberSince;
    private TextView tvTotalTasks, tvCompletedTasks;
    private TextView tvDailyGoalLabel;
    private SeekBar  seekDailyGoal;
    private Spinner  spinnerFocusLength;
    private SwitchMaterial switchDarkMode;
    private Button   btnEditName, btnLogout;

    private FirebaseFirestore db;
    private ListenerRegistration taskListener;
    private PrefsManager prefs;

    // Focus length options (minutes) matching the string-array
    private static final int[] FOCUS_VALUES = {15, 25, 45, 50};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db    = FirebaseFirestore.getInstance();
        prefs = new PrefsManager(requireContext());

        // Bind views
        tvProfileName    = view.findViewById(R.id.tvProfileName);
        tvProfileEmail   = view.findViewById(R.id.tvProfileEmail);
        tvMemberSince    = view.findViewById(R.id.tvMemberSince);
        tvTotalTasks     = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        tvDailyGoalLabel = view.findViewById(R.id.tvDailyGoalLabel);
        seekDailyGoal    = view.findViewById(R.id.seekDailyGoal);
        spinnerFocusLength = view.findViewById(R.id.spinnerFocusLength);
        switchDarkMode   = view.findViewById(R.id.switchDarkMode);
        btnEditName      = view.findViewById(R.id.btnEditName);
        btnLogout        = view.findViewById(R.id.btnLogout);

        // Fill profile from prefs (fast path, no Firestore round-trip)
        tvProfileName.setText(prefs.getUserName());
        tvProfileEmail.setText(prefs.getUserEmail());
        long since = prefs.getMemberSince();
        tvMemberSince.setText(since > 0
                ? getString(R.string.label_member_since, DateUtils.formatDisplay(since))
                : "");

        // Settings: daily goal (SeekBar step = 15, range 30–480, so max = 30 steps)
        int goalMin  = prefs.getDailyGoalMinutes();
        int progress = (goalMin - 30) / 15; // map to 0-30
        seekDailyGoal.setProgress(Math.max(0, Math.min(30, progress)));
        updateGoalLabel(goalMin);

        seekDailyGoal.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int mins = 30 + p * 15;
                prefs.setDailyGoalMinutes(mins);
                updateGoalLabel(mins);
            }
        });

        // Focus length spinner
        ArrayAdapter<CharSequence> focusAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.focus_lengths, android.R.layout.simple_spinner_item);
        focusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFocusLength.setAdapter(focusAdapter);
        // Select saved value
        int savedFocus = prefs.getFocusMinutes();
        for (int i = 0; i < FOCUS_VALUES.length; i++) {
            if (FOCUS_VALUES[i] == savedFocus) { spinnerFocusLength.setSelection(i); break; }
        }
        spinnerFocusLength.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                prefs.setFocusMinutes(FOCUS_VALUES[pos]);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });

        // Dark mode switch
        switchDarkMode.setChecked(prefs.isDarkMode());
        switchDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setDarkMode(checked);
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // Edit name dialog
        btnEditName.setOnClickListener(v -> showEditNameDialog());

        // Logout
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    @Override
    public void onStart() {
        super.onStart();
        attachTaskListener();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (taskListener != null) taskListener.remove();
    }

    // Listen for task stats (total + completed count)
    private void attachTaskListener() {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        taskListener = db.collection("users").document(uid).collection("tasks")
                .addSnapshotListener((snapshots, e) -> {
                    if (!isAdded() || snapshots == null) return;
                    int total = snapshots.size(), completed = 0;
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        Boolean done = doc.getBoolean("completed");
                        if (Boolean.TRUE.equals(done)) completed++;
                    }
                    tvTotalTasks.setText(String.valueOf(total));
                    tvCompletedTasks.setText(String.valueOf(completed));
                });
    }

    // Dialog to edit display name
    private void showEditNameDialog() {
        EditText et = new EditText(requireContext());
        et.setHint(getString(R.string.hint_new_name));
        et.setText(prefs.getUserName());
        et.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.label_edit_name))
                .setView(et)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String newName = et.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(getContext(), getString(R.string.error_name_empty), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateName(newName);
                })
                .show();
    }

    // Save new name to Firestore and prefs
    private void updateName(String name) {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        try {
            db.collection("users").document(uid)
                    .update("name", name)
                    .addOnSuccessListener(v -> {
                        prefs.setUserName(name);
                        tvProfileName.setText(name);
                        Toast.makeText(getContext(), getString(R.string.toast_profile_updated), Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(getContext(), getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Logout confirmation dialog
    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_confirm_logout, (d, w) -> logout())
                .show();
    }

    // Sign out Firebase, clear session, go to Login
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        prefs.clearSession();
        Toast.makeText(getContext(), getString(R.string.toast_logged_out), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    // Update the daily goal label text
    private void updateGoalLabel(int mins) {
        tvDailyGoalLabel.setText(getString(R.string.label_daily_goal, mins));
    }
}
