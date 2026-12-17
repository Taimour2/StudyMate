package com.studymate.app.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.studymate.app.R;
import com.studymate.app.models.Task;
import com.studymate.app.utils.DateUtils;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

// One screen used for both creating a new task and editing an existing one
public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputLayout    tilTitle, tilDescription;
    private TextInputEditText  etTitle, etDescription;
    private Spinner            spinnerSubject;
    private TextView           tvDueDate;
    private RadioGroup         rgPriority;
    private RadioButton        rbHigh, rbMedium, rbLow;
    private Button             btnSave;
    private LinearProgressIndicator progressSave;

    private FirebaseFirestore db;
    private String uid;

    private Task   existingTask = null; // null = create mode
    private long   dueDateMillis = 0;
    private String dueDateText   = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db  = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";

        // --- Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- Bind views ---
        tilTitle       = findViewById(R.id.tilTitle);
        tilDescription = findViewById(R.id.tilDescription);
        etTitle        = findViewById(R.id.etTitle);
        etDescription  = findViewById(R.id.etDescription);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        tvDueDate      = findViewById(R.id.tvDueDate);
        rgPriority     = findViewById(R.id.rgPriority);
        rbHigh         = findViewById(R.id.rbHigh);
        rbMedium       = findViewById(R.id.rbMedium);
        rbLow          = findViewById(R.id.rbLow);
        btnSave        = findViewById(R.id.btnSave);
        progressSave   = findViewById(R.id.progressSave);

        // --- Subject spinner ---
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.subjects, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(adapter);

        // --- Date picker ---
        ImageView ivPickDate = findViewById(R.id.ivPickDate);
        View.OnClickListener pickDate = v -> showDatePicker();
        ivPickDate.setOnClickListener(pickDate);
        tvDueDate.setOnClickListener(pickDate);

        // --- Check if edit mode (task passed as Serializable extra) ---
        if (getIntent().getSerializableExtra("task") != null) {
            existingTask = (Task) getIntent().getSerializableExtra("task");
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(getString(R.string.title_edit_task));
            prefillForm(existingTask);
        } else {
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(getString(R.string.title_add_task));
        }

        // --- Save button ---
        btnSave.setOnClickListener(v -> attemptSave());
    }

    // Pre-fill all fields when editing an existing task
    private void prefillForm(Task task) {
        etTitle.setText(task.getTitle());
        etDescription.setText(task.getDescription());

        // Subject spinner selection
        String[] subjects = getResources().getStringArray(R.array.subjects);
        for (int i = 0; i < subjects.length; i++) {
            if (subjects[i].equals(task.getSubject())) {
                spinnerSubject.setSelection(i);
                break;
            }
        }

        // Due date
        if (task.getDueMillis() > 0) {
            dueDateMillis = task.getDueMillis();
            dueDateText   = task.getDueDate();
            tvDueDate.setText(dueDateText);
            tvDueDate.setTextColor(getResources().getColor(R.color.colorTextPrimary, null));
        }

        // Priority radio
        switch (task.getPriority() != null ? task.getPriority() : "Low") {
            case "High":   rbHigh.setChecked(true);   break;
            case "Medium": rbMedium.setChecked(true); break;
            default:       rbLow.setChecked(true);    break;
        }
    }

    // Open the system DatePickerDialog
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        // If a date is already set, open picker at that date
        if (dueDateMillis > 0) cal.setTimeInMillis(dueDateMillis);

        new DatePickerDialog(this, (view, year, month, day) -> {
            // Build a Calendar at midnight for the chosen day
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day, 0, 0, 0);
            chosen.set(Calendar.MILLISECOND, 0);
            dueDateMillis = chosen.getTimeInMillis();
            dueDateText   = DateUtils.formatMillis(dueDateMillis);
            tvDueDate.setText(dueDateText);
            tvDueDate.setTextColor(getResources().getColor(R.color.colorTextPrimary, null));
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    // Validate fields and either create or update
    private void attemptSave() {
        // Clear previous errors
        tilTitle.setError(null);

        String title       = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String subject     = spinnerSubject.getSelectedItem() != null
                ? spinnerSubject.getSelectedItem().toString() : "Other";

        // Validate title
        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.error_field_required));
            return;
        }

        // Determine priority from radio selection
        String priority = "Low";
        int radioId = rgPriority.getCheckedRadioButtonId();
        if (radioId == R.id.rbHigh)        priority = "High";
        else if (radioId == R.id.rbMedium) priority = "Medium";

        setLoading(true);

        if (existingTask == null) {
            createTask(title, description, subject, priority);
        } else {
            updateTask(title, description, subject, priority);
        }
    }

    // Create a new task document in Firestore
    private void createTask(String title, String desc, String subject, String priority) {
        long now = System.currentTimeMillis();

        // Build the data map
        Map<String, Object> data = new HashMap<>();
        data.put("title",       title);
        data.put("description", desc);
        data.put("subject",     subject);
        data.put("dueDate",     dueDateText);
        data.put("dueMillis",   dueDateMillis);
        data.put("priority",    priority);
        data.put("completed",   false);
        data.put("createdAt",   now);

        try {
            db.collection("users").document(uid).collection("tasks")
                    .add(data)
                    .addOnSuccessListener(docRef -> {
                        // Also store the generated id inside the document
                        docRef.update("id", docRef.getId());
                        setLoading(false);
                        Toast.makeText(this, getString(R.string.toast_task_added), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        setLoading(false);
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } catch (Exception e) {
            setLoading(false);
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Update an existing task document in Firestore
    private void updateTask(String title, String desc, String subject, String priority) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("title",       title);
        updates.put("description", desc);
        updates.put("subject",     subject);
        updates.put("dueDate",     dueDateText);
        updates.put("dueMillis",   dueDateMillis);
        updates.put("priority",    priority);

        try {
            db.collection("users").document(uid)
                    .collection("tasks").document(existingTask.getId())
                    .update(updates)
                    .addOnSuccessListener(v -> {
                        setLoading(false);
                        Toast.makeText(this, getString(R.string.toast_task_updated), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        setLoading(false);
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } catch (Exception e) {
            setLoading(false);
            Toast.makeText(this, getString(R.string.toast_error_generic), Toast.LENGTH_SHORT).show();
        }
    }

    // Show or hide progress and lock save button
    private void setLoading(boolean loading) {
        progressSave.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }
}
