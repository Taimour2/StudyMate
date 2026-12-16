package com.studymate.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.studymate.app.models.Task;
import com.studymate.app.utils.DateUtils;
import com.studymate.app.utils.PrefsManager;
import com.studymate.app.utils.Quotes;

import java.util.ArrayList;
import java.util.List;

// Dashboard: greeting, banner, progress, stats, quote, next-up tasks
public class HomeFragment extends Fragment {

    private TextView tvDate, tvGreeting, tvStudyProgress, tvQuote, tvDueToday, tvPending, tvNoUpcoming;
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

        prefs = new PrefsManager(requireContext());
        db    = FirebaseFirestore.getInstance();

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        dbRef = FirebaseDatabase.getInstance().getReference("studyLogs").child(uid);

        // Set header
        tvDate.setText(DateUtils.formatHeader(System.currentTimeMillis()));
        String name = "";
        if (getArguments() != null) name = getArguments().getString("userName", "");
        if (name.isEmpty()) name = prefs.getUserName();
        tvGreeting.setText(DateUtils.getGreeting() + ", " + name);

        // Show random quote
        tvQuote.setText(Quotes.getRandom());
        ivRefreshQuote.setOnClickListener(v -> tvQuote.setText(Quotes.getRandom()));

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
    public void onStop() {
        super.onStop();
        if (taskListener != null) taskListener.remove();
        if (logListener  != null) dbRef.removeEventListener(logListener);
    }

    // Listen for task changes on Firestore
    private void attachTaskListener() {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        taskListener = db.collection("users").document(uid).collection("tasks")
                .orderBy("dueMillis")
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
                    updateStats();
                    updateNextUp();
                });
    }

    // Listen for study logs in Realtime DB to compute today's minutes
    private void attachLogListener() {
        logListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                int totalToday = 0;
                for (DataSnapshot child : snapshot.getChildren()) {
                    Long ts  = child.child("timestamp").getValue(Long.class);
                    Long min = child.child("minutes").getValue(Long.class);
                    if (ts != null && min != null && DateUtils.isToday(ts)) {
                        totalToday += min.intValue();
                    }
                }
                updateProgressCard(totalToday);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { /* ignore */ }
        };
        dbRef.addValueEventListener(logListener);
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

    // Create a single next-up row view
    private View buildNextUpRow(Task task) {
        View row = getLayoutInflater().inflate(R.layout.item_nextup_task, layoutNextUp, false);
        TextView tvTitle    = row.findViewById(R.id.tvNextUpTitle);
        TextView tvSub      = row.findViewById(R.id.tvNextUpSub);
        TextView tvPriority = row.findViewById(R.id.tvNextUpPriority);

        tvTitle.setText(task.getTitle());
        String due = DateUtils.isToday(task.getDueMillis()) ? "Today" : task.getDueDate();
        tvSub.setText(task.getSubject() + "  ·  " + due);

        setPriorityBadge(tvPriority, task.getPriority());

        // Tap opens TaskDetailActivity
        row.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(
                    getContext(), com.studymate.app.activities.TaskDetailActivity.class);
            intent.putExtra("task", task);
            startActivity(intent);
        });
        return row;
    }

    // Colour the priority badge text and background
    private void setPriorityBadge(TextView tv, String priority) {
        if (priority == null) priority = "Low";
        switch (priority) {
            case "High":
                tv.setText(R.string.priority_high);
                tv.setTextColor(getResources().getColor(R.color.colorPriorityHigh, null));
                tv.setBackgroundResource(R.drawable.bg_priority_high);
                break;
            case "Medium":
                tv.setText(R.string.priority_medium);
                tv.setTextColor(getResources().getColor(R.color.colorPriorityMedium, null));
                tv.setBackgroundResource(R.drawable.bg_priority_medium);
                break;
            default:
                tv.setText(R.string.priority_low);
                tv.setTextColor(getResources().getColor(R.color.colorPriorityLow, null));
                tv.setBackgroundResource(R.drawable.bg_priority_low);
        }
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
