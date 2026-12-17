package com.studymate.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.studymate.app.R;
import com.studymate.app.models.Task;
import com.studymate.app.utils.DateUtils;

// Shows full details of a task with options to mark done, edit, or delete
public class TaskDetailActivity extends AppCompatActivity {

    private TextView tvDetailTitle, tvDetailSubject, tvDetailPriority;
    private TextView tvDetailDueDate, tvDetailStatus, tvDetailCreated, tvDetailDescription;
    private Button   btnToggleStatus, btnEdit, btnDelete;
    private View     cardDescription, viewPriorityDot;
    private android.widget.LinearLayout layoutDetailPriority;

    private FirebaseFirestore db;
    private String uid;
    private Task   task; // the task passed via Intent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        db  = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        // --- Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- Bind views ---
        tvDetailTitle       = findViewById(R.id.tvDetailTitle);
        tvDetailSubject     = findViewById(R.id.tvDetailSubject);
        tvDetailPriority    = findViewById(R.id.tvDetailPriority);
        viewPriorityDot     = findViewById(R.id.viewDetailPriorityDot);
        layoutDetailPriority= findViewById(R.id.layoutDetailPriority);
        tvDetailDueDate     = findViewById(R.id.tvDetailDueDate);
        tvDetailStatus      = findViewById(R.id.tvDetailStatus);
        tvDetailCreated     = findViewById(R.id.tvDetailCreated);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        cardDescription     = findViewById(R.id.cardDescription);
        btnToggleStatus     = findViewById(R.id.btnToggleStatus);
        btnEdit             = findViewById(R.id.btnEdit);
        btnDelete           = findViewById(R.id.btnDelete);

        // --- Get task from Intent ---
        task = (Task) getIntent().getSerializableExtra("task");
        if (task == null) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateViews();

        // --- Button listeners ---
        btnToggleStatus.setOnClickListener(v -> toggleCompleted());
        btnEdit.setOnClickListener(v -> openEditScreen());
        btnDelete.setOnClickListener(v -> showDeleteDialog());
    }

    // Fill all views with the task's data
    private void populateViews() {
        tvDetailTitle.setText(task.getTitle());
        tvDetailSubject.setText(task.getSubject());
        tvDetailDueDate.setText(task.getDueDate() != null && !task.getDueDate().isEmpty()
                ? task.getDueDate() : "—");
        tvDetailCreated.setText(DateUtils.formatDisplay(task.getCreatedAt()));

        // Description card: only show if description is not empty
        String desc = task.getDescription();
        if (desc != null && !desc.isEmpty()) {
            tvDetailDescription.setText(desc);
            cardDescription.setVisibility(View.VISIBLE);
        } else {
            cardDescription.setVisibility(View.GONE);
        }

        // Status label and toggle button text
        updateStatusViews();

        // Priority badge — dot + pill matching design
        setPriorityBadge(tvDetailPriority, viewPriorityDot, layoutDetailPriority, task.getPriority());
    }

    // Update status TextView and toggle button text to match current state
    private void updateStatusViews() {
        if (task.isCompleted()) {
            tvDetailStatus.setText(getString(R.string.status_completed));
            tvDetailStatus.setTextColor(getResources().getColor(R.color.colorPriorityLow, null));
            btnToggleStatus.setText(getString(R.string.btn_mark_pending));
            btnToggleStatus.setBackgroundTintList(
                    getResources().getColorStateList(R.color.colorTextSecondary, null));
        } else {
            tvDetailStatus.setText(getString(R.string.status_pending));
            tvDetailStatus.setTextColor(getResources().getColor(R.color.colorPriorityMedium, null));
            btnToggleStatus.setText(getString(R.string.btn_mark_done));
            btnToggleStatus.setBackgroundTintList(
                    getResources().getColorStateList(R.color.colorSecondary, null));
        }
    }

    // Flip the completed flag in Firestore and update local task object
    private void toggleCompleted() {
        boolean newState = !task.isCompleted();
        try {
            db.collection("users").document(uid)
                    .collection("tasks").document(task.getId())
                    .update("completed", newState)
                    .addOnSuccessListener(v -> {
                        task.setCompleted(newState);
                        updateStatusViews();
                        String msg = newState
                                ? getString(R.string.status_completed)
                                : getString(R.string.status_pending);
                        Toast.makeText(this, "Marked as " + msg, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Launch AddEditTaskActivity in edit mode with the current task
    private void openEditScreen() {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra("task", task);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh status views in case task was edited
        if (task != null) updateStatusViews();
    }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .setPositiveButton(getString(R.string.btn_confirm_delete), (d, w) -> deleteTask())
                .show();
    }

    // Delete the task document from Firestore then close screen
    private void deleteTask() {
        try {
            db.collection("users").document(uid)
                    .collection("tasks").document(task.getId())
                    .delete()
                    .addOnSuccessListener(v -> {
                        Toast.makeText(this, getString(R.string.toast_task_deleted), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Set priority badge — dot colour + text colour + pill background
    private void setPriorityBadge(TextView tv, View dot,
                                   android.widget.LinearLayout pill, String priority) {
        if (priority == null) priority = "Low";
        int textColor, bgColor;
        String label;
        switch (priority) {
            case "High":
                label     = getString(R.string.priority_high);
                textColor = getColor(R.color.colorPriorityHigh);
                bgColor   = getColor(R.color.colorPriorityHighBg);
                break;
            case "Medium":
                label     = getString(R.string.priority_medium);
                textColor = getColor(R.color.colorPriorityMedium);
                bgColor   = getColor(R.color.colorPriorityMediumBg);
                break;
            default:
                label     = getString(R.string.priority_low);
                textColor = getColor(R.color.colorPriorityLow);
                bgColor   = getColor(R.color.colorPriorityLowBg);
        }
        tv.setText(label);
        tv.setTextColor(textColor);

        android.graphics.drawable.GradientDrawable dotBg = new android.graphics.drawable.GradientDrawable();
        dotBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        dotBg.setColor(textColor);
        dot.setBackground(dotBg);

        android.graphics.drawable.GradientDrawable pillBg = new android.graphics.drawable.GradientDrawable();
        pillBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(40f);
        pillBg.setColor(bgColor);
        pill.setBackground(pillBg);
    }
}
