package com.studymate.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.studymate.app.R;
import com.studymate.app.activities.AddEditTaskActivity;
import com.studymate.app.adapters.TaskAdapter;
import com.studymate.app.models.Task;

import java.util.ArrayList;
import java.util.List;

// Shows all tasks with search, filter chips, and live Firestore updates
public class TasksFragment extends Fragment implements TaskAdapter.TaskListener {

    private RecyclerView rvTasks;
    private LinearLayout layoutEmptyState;
    private TextView tvTaskCount;
    private TextInputEditText etSearch;
    private TextView chipAll, chipPending, chipDone;
    private FloatingActionButton fabAdd;

    private TaskAdapter adapter;
    private List<Task> allTasks    = new ArrayList<>();
    private List<Task> filtered    = new ArrayList<>();

    private FirebaseFirestore db;
    private ListenerRegistration taskListener;

    private String activeFilter = "all"; // "all" | "pending" | "done"
    private String searchQuery  = "";
    private String sortMode     = "date_asc"; // "date_asc" | "date_desc" | "priority"

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        // Bind views
        rvTasks         = view.findViewById(R.id.rvTasks);
        layoutEmptyState= view.findViewById(R.id.layoutEmptyState);
        tvTaskCount     = view.findViewById(R.id.tvTaskCount);
        etSearch        = view.findViewById(R.id.etSearch);
        chipAll         = view.findViewById(R.id.chipAll);
        chipPending     = view.findViewById(R.id.chipPending);
        chipDone        = view.findViewById(R.id.chipDone);
        fabAdd          = view.findViewById(R.id.fabAdd);
        TextView chipSort = view.findViewById(R.id.chipSort);

        // RecyclerView setup
        adapter = new TaskAdapter(requireContext(), filtered, this);
        rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTasks.setAdapter(adapter);

        // FAB opens AddEditTaskActivity in create mode
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(getContext(), AddEditTaskActivity.class)));

        // Empty-state button also opens add screen
        view.findViewById(R.id.btnAddEmpty).setOnClickListener(v ->
                startActivity(new Intent(getContext(), AddEditTaskActivity.class)));

        // Filter chips
        chipAll.setOnClickListener(v     -> setFilter("all"));
        chipPending.setOnClickListener(v -> setFilter("pending"));
        chipDone.setOnClickListener(v    -> setFilter("done"));
        chipSort.setOnClickListener(v -> showSortMenu(v));

        // Live search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                searchQuery = s.toString().trim().toLowerCase();
                applyFilterAndSearch();
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        attachListener();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (taskListener != null) taskListener.remove();
    }

    // Attach Firestore snapshot listener ordered by dueMillis
    private void attachListener() {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        taskListener = db.collection("users").document(uid).collection("tasks")
                .addSnapshotListener((snapshots, e) -> {
                    if (!isAdded()) return;
                    if (e != null) {
                        android.util.Log.e("Tasks", "Firestore error: " + e.getMessage());
                        Toast.makeText(getContext(), "Error loading tasks: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshots == null) return;

                    allTasks.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        Task t = doc.toObject(Task.class);
                        if (t != null) {
                            t.setId(doc.getId());
                            allTasks.add(t);
                        }
                    }
                    // Sort client-side — no Firestore index required
                    applySortToAllTasks();
                    applyFilterAndSearch();
                });
    }

    // Apply both the chip filter and search text client-side
    private void applyFilterAndSearch() {
        filtered.clear();
        for (Task t : allTasks) {
            // Filter check
            if (activeFilter.equals("pending") &&  t.isCompleted()) continue;
            if (activeFilter.equals("done")    && !t.isCompleted()) continue;
            // Search check (title or subject)
            if (!searchQuery.isEmpty()) {
                boolean match = t.getTitle().toLowerCase().contains(searchQuery)
                        || t.getSubject().toLowerCase().contains(searchQuery);
                if (!match) continue;
            }
            filtered.add(t);
        }

        adapter.updateList(filtered);

        // Show/hide empty state
        boolean isEmpty = filtered.isEmpty();
        rvTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        // Task count label + completion %
        if (!filtered.isEmpty()) {
            tvTaskCount.setVisibility(View.VISIBLE);
            int done = 0;
            for (Task t : filtered) if (t.isCompleted()) done++;
            int pct = (int) ((done / (float) filtered.size()) * 100);
            String label = getString(R.string.label_task_count, filtered.size());
            if (pct > 0) label += "  \u00B7  " + pct + "% done";
            tvTaskCount.setText(label);
        } else {
            tvTaskCount.setVisibility(View.GONE);
        }
    }

    // Show a popup menu for sort options
    private void showSortMenu(View anchor) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, 1, 0, "Date: Earliest first");
        popup.getMenu().add(0, 2, 1, "Date: Latest first");
        popup.getMenu().add(0, 3, 2, "Priority: High first");
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: sortMode = "date_asc";   break;
                case 2: sortMode = "date_desc";  break;
                case 3: sortMode = "priority";   break;
            }
            applySortToAllTasks();
            applyFilterAndSearch();
            return true;
        });
        popup.show();
    }

    // Apply the current sort mode to allTasks
    private void applySortToAllTasks() {
        switch (sortMode) {
            case "date_desc":
                allTasks.sort((a, b) -> Long.compare(b.getDueMillis(), a.getDueMillis()));
                break;
            case "priority":
                allTasks.sort((a, b) -> priorityRank(a.getPriority()) - priorityRank(b.getPriority()));
                break;
            default: // date_asc — tasks without date go to end
                allTasks.sort((a, b) -> {
                    long ma = a.getDueMillis(), mb = b.getDueMillis();
                    if (ma == 0 && mb == 0) return 0;
                    if (ma == 0) return 1;   // no date → goes last
                    if (mb == 0) return -1;
                    return Long.compare(ma, mb);
                });
                break;
        }
    }

    // High=0, Medium=1, Low=2 for sort
    private int priorityRank(String p) {
        if ("High".equals(p))   return 0;
        if ("Medium".equals(p)) return 1;
        return 2;
    }

    // Legacy kept for initial load
    private void sortByDue() {
        sortMode = "date_asc";
        applySortToAllTasks();
        applyFilterAndSearch();
    }

    // Change active filter and update chip visuals
    private void setFilter(String filter) {
        activeFilter = filter;

        // Reset ALL chips to unselected style first
        int unselectedBg   = R.drawable.bg_chip;
        int unselectedText = R.color.sm_text_primary;
        chipAll.setBackgroundResource(unselectedBg);
        chipAll.setTextColor(requireContext().getColor(unselectedText));
        chipPending.setBackgroundResource(unselectedBg);
        chipPending.setTextColor(requireContext().getColor(unselectedText));
        chipDone.setBackgroundResource(unselectedBg);
        chipDone.setTextColor(requireContext().getColor(unselectedText));

        // Apply SELECTED style to the active chip
        TextView selected = filter.equals("pending") ? chipPending
                : filter.equals("done") ? chipDone : chipAll;
        selected.setBackgroundResource(R.drawable.bg_chip_selected);   // filled indigo
        selected.setTextColor(requireContext().getColor(R.color.white));

        applyFilterAndSearch();
    }

    // --- TaskAdapter.TaskListener callbacks ---

    @Override
    public void onTaskClick(Task task) {
        // Open detail screen
        Intent intent = new Intent(getContext(), com.studymate.app.activities.TaskDetailActivity.class);
        intent.putExtra("task", task);
        startActivity(intent);
    }

    @Override
    public void onCheckChanged(Task task, boolean isChecked) {
        // Toggle completed flag directly in Firestore
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        try {
            db.collection("users").document(uid)
                    .collection("tasks").document(task.getId())
                    .update("completed", isChecked)
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(getContext(), getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTaskLongClick(Task task) {
        // Show delete confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_confirm_delete, (d, w) -> deleteTask(task))
                .show();
    }

    // Delete task document from Firestore
    private void deleteTask(Task task) {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
        if (uid.isEmpty()) return;

        try {
            db.collection("users").document(uid)
                    .collection("tasks").document(task.getId())
                    .delete()
                    .addOnSuccessListener(v ->
                            Toast.makeText(getContext(), getString(R.string.toast_task_deleted), Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(getContext(), getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }
}
