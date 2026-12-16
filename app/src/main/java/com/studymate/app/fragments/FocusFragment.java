package com.studymate.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.studymate.app.R;
import com.studymate.app.activities.StudyLogActivity;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Focus timer screen: countdown with pause/resume, saves session to Realtime DB
public class FocusFragment extends Fragment {

    private Spinner spinnerSubject;
    private TextView tvTimer, tvTodayMinutes, chipTest1Min;
    private Button btnStart, btnPause, btnReset, btnViewHistory;
    private CircularProgressIndicator circularProgress;

    private CountDownTimer countDownTimer;
    private long totalMillis;        // full session length
    private long remainingMillis;    // millis left when paused
    private boolean isRunning = false;

    private DatabaseReference dbRef;
    private ValueEventListener logListener;
    private PrefsManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_focus, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new PrefsManager(requireContext());

        // Set up Realtime DB reference for this user
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);

        // Bind views
        spinnerSubject  = view.findViewById(R.id.spinnerSubject);
        tvTimer         = view.findViewById(R.id.tvTimer);
        circularProgress= view.findViewById(R.id.circularProgress);
        btnStart        = view.findViewById(R.id.btnStart);
        btnPause        = view.findViewById(R.id.btnPause);
        btnReset        = view.findViewById(R.id.btnReset);
        chipTest1Min    = view.findViewById(R.id.chipTest1Min);
        tvTodayMinutes  = view.findViewById(R.id.tvTodayMinutes);
        btnViewHistory  = view.findViewById(R.id.btnViewHistory);

        // Populate subject spinner
        ArrayAdapter<CharSequence> subjectAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.subjects, android.R.layout.simple_spinner_item);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(subjectAdapter);

        // Set initial duration from prefs
        totalMillis     = prefs.getFocusMinutes() * 60_000L;
        remainingMillis = totalMillis;
        updateTimerDisplay(remainingMillis);
        circularProgress.setProgress(100);

        // Button listeners
        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());
        chipTest1Min.setOnClickListener(v -> setTestMode());
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(getContext(), StudyLogActivity.class)));
    }

    @Override
    public void onStart() {
        super.onStart();
        attachLogListener();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (logListener != null) dbRef.removeEventListener(logListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Cancel timer to prevent memory leaks
        if (countDownTimer != null) countDownTimer.cancel();
    }

    // Start or resume the countdown
    private void startTimer() {
        if (isRunning) return;
        isRunning = true;
        btnStart.setEnabled(false);
        btnPause.setEnabled(true);

        countDownTimer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                updateTimerDisplay(millisUntilFinished);
                // Update circular progress (% of total remaining)
                int pct = (int) ((millisUntilFinished / (float) totalMillis) * 100);
                circularProgress.setProgress(pct);
            }

            @Override
            public void onFinish() {
                isRunning = false;
                remainingMillis = 0;
                updateTimerDisplay(0);
                circularProgress.setProgress(0);
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
                onSessionComplete();
            }
        }.start();
    }

    // Pause: cancel timer but keep remainingMillis
    private void pauseTimer() {
        if (!isRunning) return;
        isRunning = false;
        if (countDownTimer != null) countDownTimer.cancel();
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
    }

    // Reset to full duration
    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isRunning = false;
        remainingMillis = totalMillis;
        updateTimerDisplay(remainingMillis);
        circularProgress.setProgress(100);
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
    }

    // Test mode: set timer to 1 minute
    private void setTestMode() {
        if (isRunning) return;
        totalMillis     = 60_000L;
        remainingMillis = totalMillis;
        updateTimerDisplay(remainingMillis);
        circularProgress.setProgress(100);
    }

    // Called when timer reaches zero: vibrate, toast, save log
    private void onSessionComplete() {
        Toast.makeText(getContext(), getString(R.string.toast_session_complete), Toast.LENGTH_LONG).show();
        vibrateDevice();

        // Calculate minutes (round up to 1 if less than 1 min was set for testing)
        int minutes = (int) Math.max(1, totalMillis / 60_000L);
        String subject = spinnerSubject.getSelectedItem() != null
                ? spinnerSubject.getSelectedItem().toString() : "Other";
        saveStudyLog(subject, minutes);
    }

    // Short vibration on session complete
    private void vibrateDevice() {
        try {
            Vibrator v = (Vibrator) requireContext().getSystemService(android.content.Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception e) { /* ignore if vibrator unavailable */ }
    }

    // Write study session to Realtime DB studyLogs/{uid}/{pushId}
    private void saveStudyLog(String subject, int minutes) {
        try {
            String pushId = dbRef.push().getKey();
            if (pushId == null) return;

            Map<String, Object> log = new HashMap<>();
            log.put("id",        pushId);
            log.put("subject",   subject);
            log.put("minutes",   minutes);
            log.put("timestamp", System.currentTimeMillis());

            dbRef.child(pushId).setValue(log)
                    .addOnSuccessListener(v ->
                            Toast.makeText(getContext(),
                                    getString(R.string.toast_session_saved), Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(getContext(), getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Listen to study logs to show "Today: X min"
    private void attachLogListener() {
        logListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                int todayMin = 0;
                for (DataSnapshot child : snapshot.getChildren()) {
                    Long ts  = child.child("timestamp").getValue(Long.class);
                    Long min = child.child("minutes").getValue(Long.class);
                    if (ts != null && min != null && DateUtils.isToday(ts)) {
                        todayMin += min.intValue();
                    }
                }
                tvTodayMinutes.setText(getString(R.string.label_today_minutes, todayMin));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { /* ignore */ }
        };
        dbRef.addValueEventListener(logListener);
    }

    // Format millis to mm:ss and update the timer TextView
    private void updateTimerDisplay(long millis) {
        long minutes = millis / 60_000;
        long seconds = (millis % 60_000) / 1_000;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }
}
