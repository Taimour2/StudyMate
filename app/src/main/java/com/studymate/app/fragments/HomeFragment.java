package com.studymate.app.fragments;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.studymate.app.R;
import com.studymate.app.activities.MainActivity;
import com.studymate.app.activities.TaskDetailActivity;
import com.studymate.app.models.Task;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;
import com.studymate.app.utils.Quotes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Dashboard: greeting, banner, progress, stats, quote, quick notes, next-up tasks
public class HomeFragment extends Fragment {

    private TextView tvDate, tvGreeting, tvStudyProgress, tvQuote, tvDueToday, tvPending,
            tvNoUpcoming, tvAvatarInitial, tvStreak, tvStreakBadge;
    private EditText etQuickNote;
    private LinearProgressIndicator progressStudy;
    private LinearLayout layoutNextUp;
    private ImageView ivBanner, ivRefreshQuote;

    private FirebaseFirestore db;
    private DatabaseReference dbRef;
    private ListenerRegistration taskListener;
    private ValueEventListener logListener;

    private PrefsManager prefs;
    private List<Task> allTasks = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Wire views
        tvDate          = view.findViewById(R.id.tvDate);
        tvGreeting      = view.findViewById(R.id.tvGreeting);
        tvStudyProgress = view.findViewById(R.id.tvStudyProgress);
        progressStudy   = view.findViewById(R.id.progressStudy);
        tvQuote         = view.findViewById(R.id.tvQuote);
        tvDueToday      = view.findViewById(R.id.tvDueToday);
        tvPending       = view.findViewById(R.id.tvPending);
        layoutNextUp    = view.findViewById(R.id.layoutNextUp);
        tvNoUpcoming    = view.findViewById(R.id.tvNoUpcoming);
        ivBanner        = view.findViewById(R.id.ivBanner);
        ivRefreshQuote  = view.findViewById(R.id.ivRefreshQuote);
        tvAvatarInitial = view.findViewById(R.id.tvAvatarInitial);
        tvStreak        = view.findViewById(R.id.tvStreak);
        tvStreakBadge   = view.findViewById(R.id.tvStreakBadge);
        etQuickNote     = view.findViewById(R.id.etQuickNote);

        prefs = new PrefsManager(requireContext());
        db    = FirebaseFirestore.getInstance();

        String uid = prefs.getEffectiveUid();
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);

        // Set header
        tvDate.setText(DateUtils.formatHeader(System.currentTimeMillis()));
        String name = "";
        if (getArguments() != null) name = getArguments().getString("userName", "");
        if (name.isEmpty()) name = prefs.getUserName();
        tvGreeting.setText(DateUtils.getGreeting() + ", " + name);

        // Avatar: first letter of the user's name, upper-case
        String initial = name.isEmpty() ? "?" : String.valueOf(name.charAt(0)).toUpperCase();
        tvAvatarInitial.setText(initial);

        // Show random quote
        tvQuote.setText(Quotes.getRandom());
        ivRefreshQuote.setOnClickListener(v -> tvQuote.setText(Quotes.getRandom()));

        // Quick Notes feature: load & auto-save
        if (etQuickNote != null) {
            etQuickNote.setText(prefs.getQuickNotes());
            etQuickNote.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    prefs.setQuickNotes(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        // Load banner image with Glide (rounded corners)
        Glide.with(this)
                .load("https://picsum.photos/seed/studymate/800/400")
                .apply(new RequestOptions()
                        .placeholder(R.drawable.ic_error_placeholder)
                        .error(R.drawable.ic_error_placeholder)
                        .transform(new RoundedCorners(32)))
                .into(ivBanner);

        // Open focus timer from banner
        view.findViewById(R.id.tvOpenFocus).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openFocusTab();
            }
        });

        // See all tasks
        view.findViewById(R.id.tvSeeAll).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTasksTab();
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        attachTaskListener();
        attachLogListener();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh date/greeting in case day changed
        if (tvDate != null) tvDate.setText(DateUtils.formatHeader(System.currentTimeMillis()));
    }

    @Override
    public void onStop() {
        super.onStop();
        if (taskListener != null) taskListener.remove();
        if (logListener  != null) dbRef.removeEventListener(logListener);
    }

    // Listen for task changes on Firestore
    private void attachTaskListener() {
        String uid = prefs.getEffectiveUid();
        taskListener = db.collection("users").document(uid).collection("tasks")
                .addSnapshotListener((snapshots, e) -> {
                    if (!isAdded()) return;
                    if (e != null || snapshots == null) return;

                    allTasks.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        Task t = doc.toObject(Task.class);
                        if (t != null) {
                            t.setId(doc.getId());
                            allTasks.add(t);
                        }
                    }
                    // Sort client-side — no Firestore index required
                    allTasks.sort((a, b) -> Long.compare(a.getDueMillis(), b.getDueMillis()));
                    updateStats();
                    updateNextUp();
                });
    }

    // Listen for study logs in Realtime DB to compute today's minutes and streak
    private void attachLogListener() {
        logListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                int totalToday = 0;
                // Collect all unique days that had a session (epoch day number)
                Set<Long> studyDays = new HashSet<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Long ts  = child.child("timestamp").getValue(Long.class);
                    Long min = child.child("minutes").getValue(Long.class);
                    if (ts != null) {
                        if (min != null && DateUtils.isToday(ts)) totalToday += min.intValue();
                        // Day number = millis / ms-per-day
                        studyDays.add(ts / 86_400_000L);
                    }
                }
                updateProgressCard(totalToday);
                updateStreak(studyDays);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { /* ignore */ }
        };
        dbRef.addValueEventListener(logListener);
    }

    // Count consecutive days ending today
    private void updateStreak(Set<Long> studyDays) {
        if (!isAdded() || tvStreak == null) return;
        long todayDay = System.currentTimeMillis() / 86_400_000L;
        int streak = 0;
        long check = todayDay;
        // If no session today yet, check starting from yesterday
        if (!studyDays.contains(check)) {
            check = todayDay - 1;
        }
        while (studyDays.contains(check)) {
            streak++;
            check--;
        }
        tvStreak.setText(streak + (streak == 1 ? " day" : " days"));
        if (tvStreakBadge != null) {
            tvStreakBadge.setVisibility(streak >= 1 ? View.VISIBLE : View.GONE);
        }
    }

    // Compute due-today and pending counts from task list
    private void updateStats() {
        int dueToday = 0, pending = 0;
        for (Task t : allTasks) {
            if (!t.isCompleted()) {
                pending++;
                if (DateUtils.isToday(t.getDueMillis())) dueToday++;
            }
        }
        tvDueToday.setText(String.valueOf(dueToday));
        tvPending.setText(String.valueOf(pending));
    }

    // Build the "Next up" list (up to 3 pending tasks sorted by due)
    private void updateNextUp() {
        layoutNextUp.removeAllViews();
        List<Task> upcoming = new ArrayList<>();
        for (Task t : allTasks) {
            if (!t.isCompleted()) upcoming.add(t);
        }
        // allTasks already ordered by dueMillis from Firestore
        if (upcoming.isEmpty()) {
            tvNoUpcoming.setVisibility(View.VISIBLE);
            return;
        }
        tvNoUpcoming.setVisibility(View.GONE);
        int count = Math.min(3, upcoming.size());
        for (int i = 0; i < count; i++) {
            Task t = upcoming.get(i);
            View row = buildNextUpRow(t);
            layoutNextUp.addView(row);
        }
    }

    // Create a single next-up row view matching the design dot+pill badge
    private View buildNextUpRow(Task task) {
        View row = getLayoutInflater().inflate(R.layout.item_nextup_task, layoutNextUp, false);
        TextView    tvTitle         = row.findViewById(R.id.tvNextUpTitle);
        TextView    tvSub           = row.findViewById(R.id.tvNextUpSub);
        TextView    tvPriority      = row.findViewById(R.id.tvNextUpPriority);
        View        viewDot         = row.findViewById(R.id.viewNextUpDot);
        LinearLayout layoutPriority = row.findViewById(R.id.layoutNextUpPriority);

        tvTitle.setText(task.getTitle());
        String due = DateUtils.isToday(task.getDueMillis()) ? "Today" : task.getDueDate();
        tvSub.setText(task.getSubject() + "  \u00B7  " + due);

        applyPriorityBadge(tvPriority, viewDot, layoutPriority, task.getPriority());

        row.setOnClickListener(v -> {
            Intent intent = new Intent(
                    getContext(), TaskDetailActivity.class);
            intent.putExtra("task", task);
            startActivity(intent);
        });
        return row;
    }

    // Apply dot colour, label colour and pill background
    private void applyPriorityBadge(TextView tvLabel, View dot,
                                     LinearLayout pill, String priority) {
        if (priority == null) priority = "Low";
        int textColor, bgColor, dotColor;
        String label;
        switch (priority) {
            case "High":
                label     = getString(R.string.priority_high);
                textColor = getResources().getColor(R.color.sm_high_text, null);
                bgColor   = getResources().getColor(R.color.sm_high_bg, null);
                dotColor  = textColor;
                break;
            case "Medium":
                label     = getString(R.string.priority_medium);
                textColor = getResources().getColor(R.color.sm_medium_text, null);
                bgColor   = getResources().getColor(R.color.sm_medium_bg, null);
                dotColor  = textColor;
                break;
            default:
                label     = getString(R.string.priority_low);
                textColor = getResources().getColor(R.color.sm_low_text, null);
                bgColor   = getResources().getColor(R.color.sm_low_bg, null);
                dotColor  = textColor;
        }
        tvLabel.setText(label);
        tvLabel.setTextColor(textColor);

        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(dotColor);
        dot.setBackground(dotBg);

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(40f);
        pillBg.setColor(bgColor);
        pill.setBackground(pillBg);
    }

    // Update the study progress bar and label
    private void updateProgressCard(int todayMin) {
        int goal = prefs.getDailyGoalMinutes();
        int pct  = goal > 0 ? (int) ((todayMin / (float) goal) * 100) : 0;
        pct = Math.min(pct, 100);
        tvStudyProgress.setText(todayMin + " / " + goal + " min");
        progressStudy.setProgress(pct);
    }
}
