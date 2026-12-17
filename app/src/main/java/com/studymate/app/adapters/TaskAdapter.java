package com.studymate.app.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studymate.app.R;
import com.studymate.app.models.Task;
import com.studymate.app.utils.DateUtils;

import java.util.List;

// RecyclerView adapter — displays task cards matching the Figma design
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // Callback interface for item events
    public interface TaskListener {
        void onTaskClick(Task task);
        void onCheckChanged(Task task, boolean isChecked);
        void onTaskLongClick(Task task);
    }

    private final Context      context;
    private final List<Task>   tasks;
    private final TaskListener listener;

    public TaskAdapter(Context context, List<Task> tasks, TaskListener listener) {
        this.context  = context;
        this.tasks    = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder h, int position) {
        Task task = tasks.get(position);

        // Title — strike-through when completed
        h.tvTitle.setText(task.getTitle());
        if (task.isCompleted()) {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvTitle.setAlpha(0.45f);
        } else {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            h.tvTitle.setAlpha(1f);
        }

        // Subject pill
        h.tvSubject.setText(task.getSubject());

        // Due date — show "Today" or "Tomorrow" if applicable, else raw date string
        h.tvDueDate.setText(formatDueLabel(task.getDueMillis(), task.getDueDate()));

        // Checkbox
        h.cbTask.setOnCheckedChangeListener(null);
        h.cbTask.setChecked(task.isCompleted());
        h.cbTask.setOnCheckedChangeListener((btn, checked) ->
                listener.onCheckChanged(task, checked));

        // Priority badge (dot + text + background)
        applyPriorityBadge(h, task.getPriority());

        // Click / long-click
        h.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        h.itemView.setOnLongClickListener(v -> {
            listener.onTaskLongClick(task);
            return true;
        });
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    // Replace list contents and redraw
    public void updateList(List<Task> newList) {
        tasks.clear();
        tasks.addAll(newList);
        notifyDataSetChanged();
    }

    // Return "Today", "Tomorrow", or the stored date string
    private String formatDueLabel(long millis, String fallback) {
        if (millis <= 0) return fallback != null ? fallback : "";
        if (DateUtils.isToday(millis)) return "Today";
        // Check tomorrow
        long tomorrowStart = DateUtils.todayStartMillis() + 86_400_000L;
        long tomorrowEnd   = tomorrowStart + 86_400_000L - 1;
        if (millis >= tomorrowStart && millis <= tomorrowEnd) return "Tomorrow";
        return fallback != null ? fallback : DateUtils.formatDisplay(millis);
    }

    // Set dot colour, text colour, text, and pill background to match design
    private void applyPriorityBadge(TaskViewHolder h, String priority) {
        if (priority == null) priority = "Low";

        int textColor, bgColor, dotColor;
        String label;

        switch (priority) {
            case "High":
                label     = context.getString(R.string.priority_high);
                textColor = context.getColor(R.color.colorPriorityHigh);
                bgColor   = context.getColor(R.color.colorPriorityHighBg);
                dotColor  = context.getColor(R.color.colorPriorityHigh);
                break;
            case "Medium":
                label     = context.getString(R.string.priority_medium);
                textColor = context.getColor(R.color.colorPriorityMedium);
                bgColor   = context.getColor(R.color.colorPriorityMediumBg);
                dotColor  = context.getColor(R.color.colorPriorityMedium);
                break;
            default:
                label     = context.getString(R.string.priority_low);
                textColor = context.getColor(R.color.colorPriorityLow);
                bgColor   = context.getColor(R.color.colorPriorityLowBg);
                dotColor  = context.getColor(R.color.colorPriorityLow);
        }

        h.tvPriority.setText(label);
        h.tvPriority.setTextColor(textColor);

        // Dot colour via GradientDrawable
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(dotColor);
        h.viewDot.setBackground(dot);

        // Pill background
        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.RECTANGLE);
        pill.setCornerRadius(40f);
        pill.setColor(bgColor);
        h.layoutPriority.setBackground(pill);
    }

    // ViewHolder: references to views inside one item_task card
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox    cbTask;
        TextView    tvTitle, tvSubject, tvDueDate, tvPriority;
        View        viewDot;
        LinearLayout layoutPriority;

        TaskViewHolder(@NonNull View v) {
            super(v);
            cbTask         = v.findViewById(R.id.cbTask);
            tvTitle        = v.findViewById(R.id.tvTaskTitle);
            tvSubject      = v.findViewById(R.id.tvSubject);
            tvDueDate      = v.findViewById(R.id.tvDueDate);
            tvPriority     = v.findViewById(R.id.tvPriority);
            viewDot        = v.findViewById(R.id.viewPriorityDot);
            layoutPriority = v.findViewById(R.id.layoutPriority);
        }
    }
}
