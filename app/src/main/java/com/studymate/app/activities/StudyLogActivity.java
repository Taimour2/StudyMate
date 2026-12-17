package com.studymate.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Shows full history of study sessions from Realtime Database
public class StudyLogActivity extends AppCompatActivity implements StudyLogAdapter.LogListener {

    private RecyclerView  rvStudyLogs;
    private TextView      tvTotalMinutes, tvEmptyLogs;
    private LinearLayout  layoutSubjectSummary;

    private StudyLogAdapter adapter;
    private List<StudyLog>  logs = new ArrayList<>();

    private DatabaseReference dbRef;
    private ValueEventListener logListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_log);

        // Toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind views
        rvStudyLogs          = findViewById(R.id.rvStudyLogs);
        tvTotalMinutes       = findViewById(R.id.tvTotalMinutes);
        tvEmptyLogs          = findViewById(R.id.tvEmptyLogs);
        layoutSubjectSummary = findViewById(R.id.layoutSubjectSummary);

        // Set up RecyclerView (newest first — reversed)
        adapter = new StudyLogAdapter(this, logs, this);
        rvStudyLogs.setLayoutManager(new LinearLayoutManager(this));
        rvStudyLogs.setAdapter(adapter);

        // Realtime DB reference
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

    // Listen for all study logs and rebuild the list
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
                        int minutes   = minLong != null ? minLong.intValue() : 0;
                        long timestamp = ts    != null ? ts : 0L;

                        logs.add(new StudyLog(id, subject, minutes, timestamp));
                    } catch (Exception e) { /* skip malformed entry */ }
                }

                // Sort newest first
                Collections.sort(logs, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                adapter.updateList(logs);
                updateSummary();

                // Show/hide empty state
                boolean empty = logs.isEmpty();
                rvStudyLogs.setVisibility(empty ? View.GONE : View.VISIBLE);
                tvEmptyLogs.setVisibility(empty ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(StudyLogActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        dbRef.addValueEventListener(logListener);
    }

    // Build the total + per-subject summary in the header card
    private void updateSummary() {
        int total = 0;
        Map<String, Integer> subjectMap = new HashMap<>();

        for (StudyLog log : logs) {
            total += log.getMinutes();
            String sub = log.getSubject();
            subjectMap.put(sub, subjectMap.getOrDefault(sub, 0) + log.getMinutes());
        }

        tvTotalMinutes.setText(total + " min");

        // Build per-subject rows
        layoutSubjectSummary.removeAllViews();
        for (Map.Entry<String, Integer> entry : subjectMap.entrySet()) {
            TextView tv = new TextView(this);
            tv.setText(entry.getKey() + "  —  " + entry.getValue() + " min");
            tv.setTextColor(getResources().getColor(R.color.white, null));
            tv.setTextSize(13f);
            tv.setAlpha(0.85f);
            layoutSubjectSummary.addView(tv);
        }
    }

    // Long press: confirm then delete log from Realtime DB
    @Override
    public void onLogLongClick(StudyLog log) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_log_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_confirm_delete, (d, w) -> deleteLog(log))
                .show();
    }

    // Remove the entry from Realtime DB
    private void deleteLog(StudyLog log) {
        try {
            dbRef.child(log.getId()).removeValue()
                    .addOnSuccessListener(v ->
                            Toast.makeText(this, getString(R.string.toast_log_deleted), Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }
}
