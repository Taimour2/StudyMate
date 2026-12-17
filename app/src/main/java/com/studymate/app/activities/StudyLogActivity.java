package com.studymate.app.activities;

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

import com.google.firebase.auth.FirebaseAuth;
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
        // Apply dark mode
        new PrefsManager(this).isDarkMode();
        AppCompatDelegate.setDefaultNightMode(
                new PrefsManager(this).isDarkMode()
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

        // Firebase RTDB ref
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);
    }

    @Override
    protected void onStart() {
        super.onStart();
        attachListener();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (logListener != null) dbRef.removeEventListener(logListener);
    }

    private void attachListener() {
        logListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                logs.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    try {
                        String id      = child.getKey();
                        String subject = child.child("subject").getValue(String.class);
                        Long   minLong = child.child("minutes").getValue(Long.class);
                        Long   ts      = child.child("timestamp").getValue(Long.class);
                        if (subject == null) subject = "Other";
                        int minutes    = minLong != null ? minLong.intValue() : 0;
                        long timestamp = ts      != null ? ts : 0L;
                        logs.add(new StudyLog(id, subject, minutes, timestamp));
                    } catch (Exception ignored) {}
                }

                // Sort newest first
                Collections.sort(logs, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                adapter.updateList(logs);
                updateSummary();

                boolean empty = logs.isEmpty();
                rvStudyLogs.setVisibility(empty ? View.GONE  : View.VISIBLE);
                tvEmptyLogs.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(StudyLogActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        dbRef.addValueEventListener(logListener);
    }

    /**
     * Builds the summary card:
     * - Total minutes displayed as "2 h 25 min" via DateUtils.minutesLabel()
     * - Per-subject rows: subject name, minutes, horizontal progress bar
     *   ordered by most minutes first, colors cycling through BAR_COLORS
     */
    private void updateSummary() {
        int total = 0;
        // Use LinkedHashMap so we preserve insertion order for now;
        // we'll sort by value after.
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
            tvMin.setTypeface(null, android.graphics.Typeface.BOLD);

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
            android.graphics.PorterDuff.Mode mode = android.graphics.PorterDuff.Mode.SRC_IN;
            if (bar.getProgressDrawable() != null) {
                bar.getProgressDrawable().setColorFilter(barColor, mode);
            }
            // Track (background) in sm_ring_track
            android.graphics.drawable.LayerDrawable ld =
                    (android.graphics.drawable.LayerDrawable) bar.getProgressDrawable();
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
            dbRef.child(log.getId()).removeValue()
                    .addOnSuccessListener(v ->
                            Toast.makeText(this, getString(R.string.toast_log_deleted),
                                    Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
