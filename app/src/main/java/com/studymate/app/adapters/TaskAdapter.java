package com.studymate.app.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studymate.app.R;
import com.studymate.app.models.Task;

import java.util.List;

// RecyclerView adapter that displays Task objects in item_task.xml cards
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    // Interface so fragments can react to item events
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        // Title — strike through if completed
        holder.tvTitle.setText(task.getTitle());
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.5f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(1f);
        }

        // Subject pill
        holder.tvSubject.setText(task.getSubject());

        // Due date — show "Today" if due today
        String due = task.getDueDate() != null ? task.getDueDate() : "";
        holder.tvDueDate.setText(due);

        // Checkbox (suppress listener while setting to avoid callback loop)
        holder.cbTask.setOnCheckedChangeListener(null);
        holder.cbTask.setChecked(task.isCompleted());
        holder.cbTask.setOnCheckedChangeListener((btn, checked) ->
                listener.onCheckChanged(task, checked));

        // Priority badge colour
        setPriorityBadge(holder.tvPriority, task.getPriority());

        // Click listeners
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onTaskLongClick(task);
            return true;
        });
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    // Replace the displayed list and refresh
    public void updateList(List<Task> newList) {
        tasks.clear();
        tasks.addAll(newList);
        notifyDataSetChanged();
    }

    // Set priority badge text, text colour, and background
    private void setPriorityBadge(TextView tv, String priority) {
        if (priority == null) priority = "Low";
        switch (priority) {
            case "High":
                tv.setText(R.string.priority_high);
                tv.setTextColor(context.getResources().getColor(R.color.colorPriorityHigh, null));
                tv.setBackgroundResource(R.drawable.bg_priority_high);
                break;
            case "Medium":
                tv.setText(R.string.priority_medium);
                tv.setTextColor(context.getResources().getColor(R.color.colorPriorityMedium, null));
                tv.setBackgroundResource(R.drawable.bg_priority_medium);
                break;
            default:
                tv.setText(R.string.priority_low);
                tv.setTextColor(context.getResources().getColor(R.color.colorPriorityLow, null));
                tv.setBackgroundResource(R.drawable.bg_priority_low);
        }
    }

    // ViewHolder: holds references to the views in one item_task row
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTask;
        TextView tvTitle, tvSubject, tvDueDate, tvPriority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTask    = itemView.findViewById(R.id.cbTask);
            tvTitle   = itemView.findViewById(R.id.tvTaskTitle);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriority= itemView.findViewById(R.id.tvPriority);
        }
    }
}
