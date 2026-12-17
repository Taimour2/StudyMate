package com.studymate.app.fragments;

import android.content.Context;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.studymate.app.R;
import com.studymate.app.activities.StudyLogActivity;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Focus timer screen: countdown with pause/resume, saves session to Realtime DB & local fallback
public class FocusFragment extends Fragment {

    private Spinner spinnerSubject;
    private TextView tvTimer, tvTodayMinutes, chipTest1Min;
    private Button btnStart, btnPause, btnReset, btnViewHistory;
    private CircularProgressIndicator circularProgress;

    private CountDownTimer countDownTimer;
    private long totalMillis;        // full session length
    private long remainingMillis;    // millis left when paused
    private boolean isRunning    = false;
    private boolean isFastForward = false; // 10× speed debug mode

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

        // Set up Realtime DB reference for effective user ID
        String uid = prefs.getEffectiveUid();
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
        TextView chipFastForward = view.findViewById(R.id.chipFastForward);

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
        chipFastForward.setOnClickListener(v -> toggleFastForward(chipFastForward));
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(getContext(), StudyLogActivity.class)));
    }

    @Override
    public void onStart() {
        super.onStart();
        if (dbRef != null) attachLogListener();
        else updateTodayMinutesFromLocal();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (dbRef != null && logListener != null) dbRef.removeEventListener(logListener);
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

        // In fast-forward mode each tick = 10 real seconds
        long tickInterval = isFastForward ? 100L : 1000L;  // 100ms tick = 10× speed
        long tickStep     = isFastForward ? 10_000L : 1000L; // each tick removes 10 s

        countDownTimer = new CountDownTimer(remainingMillis, tickInterval) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = isFastForward
                        ? Math.max(0, remainingMillis - tickStep)
                        : millisUntilFinished;
                updateTimerDisplay(remainingMillis);
                int pct = (int) ((remainingMillis / (float) totalMillis) * 100);
                circularProgress.setProgress(Math.max(0, pct));
                if (remainingMillis <= 0) {
                    cancel();
                    isRunning = false;
                    onSessionComplete(); // handles display reset + save
                }
            }

            @Override
            public void onFinish() {
                isRunning = false;
                remainingMillis = 0;
                onSessionComplete(); // handles display reset + save
            }
        }.start();
    }

    // Toggle 10× fast-forward mode (debug)
    private void toggleFastForward(TextView chip) {
        if (isRunning) {
            pauseTimer(); // pause first, then restart with new speed
        }
        isFastForward = !isFastForward;
        chip.setText(isFastForward ? "⚡ FAST ON" : "⚡ 10× speed");
        chip.setAlpha(isFastForward ? 1.0f : 0.75f);
        Toast.makeText(getContext(),
                isFastForward ? "Fast mode ON — 10× speed" : "Fast mode OFF",
                Toast.LENGTH_SHORT).show();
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

    // Called when timer reaches zero: vibrate, toast, save log, then auto-reset
    private void onSessionComplete() {
        Toast.makeText(getContext(), getString(R.string.toast_session_complete), Toast.LENGTH_LONG).show();
        vibrateDevice();

        // Calculate minutes (round up to 1 if less than 1 min was set for testing)
        int minutes = (int) Math.max(1, totalMillis / 60_000L);
        String subject = spinnerSubject.getSelectedItem() != null
                ? spinnerSubject.getSelectedItem().toString() : "Other";
        saveStudyLog(subject, minutes);

        // Auto-reset back to the selected focus duration so it's ready for the next session
        totalMillis     = prefs.getFocusMinutes() * 60_000L;
        remainingMillis = totalMillis;
        isFastForward   = false;  // also turn off fast-forward mode
        updateTimerDisplay(remainingMillis);
        circularProgress.setProgress(100);
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
    }

    // Short vibration on session complete
    private void vibrateDevice() {
        try {
            Vibrator v = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Exception e) { /* ignore if vibrator unavailable */ }
    }

    // Write study session to Realtime DB studyLogs/{uid}/{pushId} & local backup
    private void saveStudyLog(String subject, int minutes) {
        long now    = System.currentTimeMillis();
        String uid  = prefs.getEffectiveUid();
        // Always refresh dbRef with current uid
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);

        String pushId = dbRef.push().getKey();
        if (pushId == null) pushId = "log_" + now;
        final String finalPushId = pushId;

        Map<String, Object> log = new HashMap<>();
        log.put("id",        finalPushId);
        log.put("subject",   subject);
        log.put("minutes",   minutes);
        log.put("timestamp", now);

        // Save to local backup FIRST so it's always visible even if Firebase fails
        saveLocalLogFallback(finalPushId, subject, minutes, now);
        updateTodayMinutesFromLocal();

        // Then push to Firebase
        try {
            dbRef.child(finalPushId).setValue(log)
                    .addOnSuccessListener(v -> {
                        if (isAdded()) Toast.makeText(getContext(),
                                getString(R.string.toast_session_saved), Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        // Firebase failed but local is already saved — user won't lose data
                        if (isAdded()) Toast.makeText(getContext(),
                                "Saved locally (offline mode)", Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            if (isAdded()) Toast.makeText(getContext(),
                    "Saved locally", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLocalLogFallback(String id, String subject, int minutes, long timestamp) {
        try {
            String json = prefs.getLocalLogsJson();
            JSONArray array = new JSONArray(json != null && !json.isEmpty() ? json : "[]");
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("subject", subject);
            obj.put("minutes", minutes);
            obj.put("timestamp", timestamp);
            array.put(obj);
            prefs.setLocalLogsJson(array.toString());
        } catch (Exception ignored) {}
    }

    // Listen to study logs to show "Today: X min"
    private void attachLogListener() {
        if (dbRef == null) {
            updateTodayMinutesFromLocal();
            return;
        }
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
                if (todayMin == 0) {
                    updateTodayMinutesFromLocal();
                } else if (tvTodayMinutes != null) {
                    tvTodayMinutes.setText(getString(R.string.label_today_minutes, todayMin));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                updateTodayMinutesFromLocal();
            }
        };
        dbRef.addValueEventListener(logListener);
    }

    private void updateTodayMinutesFromLocal() {
        if (!isAdded() || tvTodayMinutes == null) return;
        int todayMin = 0;
        try {
            String json = prefs.getLocalLogsJson();
            JSONArray array = new JSONArray(json != null && !json.isEmpty() ? json : "[]");
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                long ts = obj.optLong("timestamp", 0);
                int min = obj.optInt("minutes", 0);
                if (DateUtils.isToday(ts)) {
                    todayMin += min;
                }
            }
        } catch (Exception ignored) {}
        tvTodayMinutes.setText(getString(R.string.label_today_minutes, todayMin));
    }

    // Format millis to mm:ss and update the timer TextView
    private void updateTimerDisplay(long millis) {
        long minutes = millis / 60_000;
        long seconds = (millis % 60_000) / 1_000;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }
}
