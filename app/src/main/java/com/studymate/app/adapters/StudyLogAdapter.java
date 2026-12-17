package com.studymate.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studymate.app.R;
import com.studymate.app.models.StudyLog;
import com.studymate.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

// RecyclerView adapter for study session history list
public class StudyLogAdapter extends RecyclerView.Adapter<StudyLogAdapter.LogViewHolder> {

    // Callback for long-press delete
    public interface LogListener {
        void onLogLongClick(StudyLog log);
    }

    private final Context        context;
    private final List<StudyLog> logs;     // adapter owns this copy
    private final LogListener    listener;

    public StudyLogAdapter(Context context, List<StudyLog> logs, LogListener listener) {
        this.context  = context;
        this.logs     = new ArrayList<>(logs); // defensive copy — never shared
        this.listener = listener;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_study_log, parent, false);
        return new LogViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder h, int position) {
        StudyLog log = logs.get(position);

        h.tvSubject.setText(log.getSubject());
        // "Wed, Dec 16 · 8:30 AM" format from DateUtils
        h.tvDate.setText(DateUtils.sessionTime(log.getTimestamp()));
        h.tvMinutes.setText(log.getMinutes() + " min");

        // Long press triggers delete dialog in activity
        h.itemView.setOnLongClickListener(v -> {
            listener.onLogLongClick(log);
            return true;
        });
    }

    @Override
    public int getItemCount() { return logs.size(); }

    // Replace list and redraw
    public void updateList(List<StudyLog> newList) {
        logs.clear();
        logs.addAll(newList);
        notifyDataSetChanged();
    }

    // ViewHolder: references to views inside item_study_log
    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDate, tvMinutes;

        LogViewHolder(@NonNull View v) {
            super(v);
            tvSubject = v.findViewById(R.id.tvLogSubject);
            tvDate    = v.findViewById(R.id.tvLogDate);
            tvMinutes = v.findViewById(R.id.tvLogMinutes);
        }
    }
}
