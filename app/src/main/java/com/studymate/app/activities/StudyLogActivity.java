package com.studymate.app.activities;

import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.studymate.app.R;
import com.studymate.app.adapters.StudyLogAdapter;
import com.studymate.app.models.StudyLog;
import com.studymate.app.utils.ConfirmDialog;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Study History screen (design page 11):
 * - Weekly summary card with eyebrow, big total time, TOTAL pill, per-subject progress bars
 * - "Recent sessions" header
 * - Session cards: book icon, subject, datetime, teal minutes pill
 */
public class StudyLogActivity extends AppCompatActivity implements StudyLogAdapter.LogListener {

    private RecyclerView  rvStudyLogs;
    private TextView      tvTotalMinutes, tvEmptyLogs, tvWeekLabel;
    private LinearLayout  layoutSubjectSummary;

    private StudyLogAdapter adapter;
    private List<StudyLog>  logs = new ArrayList<>();

    private DatabaseReference dbRef;
    private ValueEventListener logListener;
    private PrefsManager prefs;

    // Progress bar colors cycling through indigo → teal → light indigo
    private static final int[] BAR_COLORS = {
        0xFF4F46E5,  // sm_primary (indigo)
        0xFF14B8A6,  // sm_teal
        0xFF818CF8,  // sm_bar_light (soft indigo)
        0xFF6366F1,  // indigo-500
        0xFF34D399,  // emerald
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = new PrefsManager(this);

        // Apply dark mode
        AppCompatDelegate.setDefaultNightMode(
                prefs.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_log);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind views
        rvStudyLogs          = findViewById(R.id.rvStudyLogs);
        tvTotalMinutes       = findViewById(R.id.tvTotalMinutes);
        tvEmptyLogs          = findViewById(R.id.tvEmptyLogs);
        tvWeekLabel          = findViewById(R.id.tvWeekLabel);
        layoutSubjectSummary = findViewById(R.id.layoutSubjectSummary);

        // Week range eyebrow label
        tvWeekLabel.setText("THIS WEEK  \u00B7  " + DateUtils.weekRange());

        // RecyclerView
        adapter = new StudyLogAdapter(this, logs, this);
        rvStudyLogs.setLayoutManager(new LinearLayoutManager(this));
        rvStudyLogs.setNestedScrollingEnabled(false);
        rvStudyLogs.setAdapter(adapter);

        // Firebase RTDB ref with effective UID resolution
        String uid = prefs.getEffectiveUid();
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Show local logs immediately so screen is never blank
        loadLocalLogs();
        // Then try to get Firebase data (will update if available)
        if (dbRef != null) attachListener();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (dbRef != null && logListener != null) dbRef.removeEventListener(logListener);
    }

    private void attachListener() {
        logListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                // Start from local logs, then merge Firebase data on top
                // so we never lose locally-saved sessions
                List<StudyLog> merged = new ArrayList<>();

                // 1. Load local logs first
                try {
                    String json = prefs.getLocalLogsJson();
                    org.json.JSONArray array = new org.json.JSONArray(
                            json != null && !json.isEmpty() ? json : "[]");
                    for (int i = 0; i < array.length(); i++) {
                        org.json.JSONObject obj = array.getJSONObject(i);
                        merged.add(new StudyLog(
                                obj.optString("id", "l_" + i),
                                obj.optString("subject", "Other"),
                                obj.optInt("minutes", 0),
                                obj.optLong("timestamp", 0)));
                    }
                } catch (Exception ignored) {}

                // 2. Merge Firebase logs, deduplicating by ID
                java.util.Set<String> seenIds = new java.util.HashSet<>();
                for (StudyLog l : merged) seenIds.add(l.getId());

                for (DataSnapshot child : snapshot.getChildren()) {
                    try {
                        String id      = child.getKey();
                        if (id != null && seenIds.contains(id)) continue; // already have it
                        String subject = child.child("subject").getValue(String.class);
                        Long   minLong = child.child("minutes").getValue(Long.class);
                        Long   ts      = child.child("timestamp").getValue(Long.class);
                        if (subject == null) subject = "Other";
                        int minutes    = minLong != null ? minLong.intValue() : 0;
                        long timestamp = ts      != null ? ts : 0L;
                        merged.add(new StudyLog(id, subject, minutes, timestamp));
                        if (id != null) seenIds.add(id);
                    } catch (Exception ignored) {}
                }

                // 3. Sort newest first and display
                Collections.sort(merged, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                logs.clear();
                logs.addAll(merged);
                adapter.updateList(logs);
                updateSummary();

                boolean empty = logs.isEmpty();
                rvStudyLogs.setVisibility(empty ? View.GONE  : View.VISIBLE);
                tvEmptyLogs.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Firebase failed — local logs already shown, nothing to do
                android.util.Log.w("StudyLog", "Firebase cancelled: " + error.getMessage());
            }
        };
        dbRef.addValueEventListener(logListener);
    }

    private void loadLocalLogs() {
        logs.clear();
        try {
            String json = prefs.getLocalLogsJson();
            org.json.JSONArray array = new org.json.JSONArray(
                    json != null && !json.isEmpty() ? json : "[]");
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject obj = array.getJSONObject(i);
                String id      = obj.optString("id", "log_" + i);
                String subject = obj.optString("subject", "Other");
                int    minutes = obj.optInt("minutes", 0);
                long timestamp = obj.optLong("timestamp", 0);
                logs.add(new StudyLog(id, subject, minutes, timestamp));
            }
        } catch (Exception ignored) {}

        Collections.sort(logs, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
        adapter.updateList(logs);
        updateSummary();

        boolean empty = logs.isEmpty();
        rvStudyLogs.setVisibility(empty ? View.GONE  : View.VISIBLE);
        tvEmptyLogs.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    /**
     * Builds the summary card:
     * - Total minutes displayed as "2 h 25 min" via DateUtils.minutesLabel()
     * - Per-subject rows: subject name, minutes, horizontal progress bar
     *   ordered by most minutes first, colors cycling through BAR_COLORS
     */
    private void updateSummary() {
        int total = 0;
        Map<String, Integer> subjectMap = new LinkedHashMap<>();
        for (StudyLog log : logs) {
            total += log.getMinutes();
            String sub = log.getSubject();
            subjectMap.put(sub, subjectMap.getOrDefault(sub, 0) + log.getMinutes());
        }

        // Show "2 h 25 min" format
        tvTotalMinutes.setText(DateUtils.minutesLabel(total));

        // Sort subjects by minutes descending
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(subjectMap.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());

        layoutSubjectSummary.removeAllViews();

        int colorIndex = 0;
        for (Map.Entry<String, Integer> entry : entries) {
            String subject = entry.getKey();
            int    minutes = entry.getValue();
            int    barColor = BAR_COLORS[colorIndex % BAR_COLORS.length];
            colorIndex++;

            // Subject row: name + minutes label
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = dpToPx(2);
            row.setLayoutParams(rowParams);

            TextView tvSubject = new TextView(this);
            tvSubject.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tvSubject.setText(subject);
            tvSubject.setTextColor(getColor(R.color.sm_text_secondary));
            tvSubject.setTextSize(13f);

            TextView tvMin = new TextView(this);
            tvMin.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            tvMin.setText(minutes + " min");
            tvMin.setTextColor(getColor(R.color.sm_text_primary));
            tvMin.setTextSize(13f);
            tvMin.setTypeface(null, Typeface.BOLD);

            row.addView(tvSubject);
            row.addView(tvMin);
            layoutSubjectSummary.addView(row);

            // Progress bar
            ProgressBar bar = new ProgressBar(this, null,
                    android.R.attr.progressBarStyleHorizontal);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(6));
            barParams.bottomMargin = dpToPx(12);
            bar.setLayoutParams(barParams);
            bar.setMax(total > 0 ? total : 1);
            bar.setProgress(minutes);

            // Tint the progress bar with the cycling color
            PorterDuff.Mode mode = PorterDuff.Mode.SRC_IN;
            if (bar.getProgressDrawable() != null) {
                bar.getProgressDrawable().setColorFilter(barColor, mode);
            }
            // Track (background) in sm_ring_track
            LayerDrawable ld =
                    (LayerDrawable) bar.getProgressDrawable();
            if (ld != null && ld.getNumberOfLayers() > 0) {
                ld.getDrawable(0).setColorFilter(0xFFDDDAF7, mode); // sm_ring_track
            }

            layoutSubjectSummary.addView(bar);
        }
    }

    // Confirm then delete log
    @Override
    public void onLogLongClick(StudyLog log) {
        ConfirmDialog.deleteLog(this, () -> deleteLog(log));
    }

    private void deleteLog(StudyLog log) {
        try {
            if (dbRef != null) {
                dbRef.child(log.getId()).removeValue();
            }
            // Remove from local JSON fallback as well
            removeLocalLog(log.getId());
            Toast.makeText(this, getString(R.string.toast_log_deleted), Toast.LENGTH_SHORT).show();
            loadLocalLogs();
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    private void removeLocalLog(String id) {
        try {
            String json = prefs.getLocalLogsJson();
            org.json.JSONArray array    = new org.json.JSONArray(
                    json != null && !json.isEmpty() ? json : "[]");
            org.json.JSONArray newArray = new org.json.JSONArray();
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject obj = array.getJSONObject(i);
                if (!id.equals(obj.optString("id", ""))) newArray.put(obj);
            }
            prefs.setLocalLogsJson(newArray.toString());
        } catch (Exception ignored) {}
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
