package com.studymate.app.utils;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.studymate.app.R;

/** Reusable confirm dialog — DESIGN_SPEC section 9. */
public class ConfirmDialog {

    public interface OnConfirmed { void onConfirmed(); }

    public static void show(Context ctx, String title, String message,
                             String positiveLabel, boolean danger, OnConfirmed cb) {

        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_confirm, null, false);

        TextView tv1  = view.findViewById(R.id.tvDialogTitle);
        TextView tv2  = view.findViewById(R.id.tvDialogMessage);
        MaterialButton btnCancel   = view.findViewById(R.id.btnDialogCancel);
        MaterialButton btnPositive = view.findViewById(R.id.btnDialogPositive);

        tv1.setText(title);
        tv2.setText(message);
        btnPositive.setText(positiveLabel);

        if (!danger) {
            btnPositive.setBackgroundTintList(ctx.getColorStateList(R.color.sm_primary));
            btnPositive.setTextColor(ctx.getColor(R.color.white));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setView(view)
                .setBackground(new ColorDrawable(Color.TRANSPARENT))
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnPositive.setOnClickListener(v -> { dialog.dismiss(); cb.onConfirmed(); });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    public static void deleteTask(Context ctx, String taskTitle, OnConfirmed cb) {
        show(ctx, "Delete this task?",
                "\u201C" + taskTitle + "\u201D will be permanently removed from your task list.",
                "Delete", true, cb);
    }

    public static void deleteLog(Context ctx, OnConfirmed cb) {
        show(ctx, "Delete this session?", "This study session will be permanently removed.",
                "Delete", true, cb);
    }

    public static void logout(Context ctx, OnConfirmed cb) {
        show(ctx, "Log out?", "You will need to sign in again.", "Log out", false, cb);
    }
}