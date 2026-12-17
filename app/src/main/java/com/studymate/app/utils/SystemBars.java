package com.studymate.app.utils;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Helper to configure status/nav bar appearance per screen.
 * DESIGN_SPEC section 0: edge-to-edge, transparent status bar on
 * gradient screens (Splash/Login/SignUp/Profile header), dark icons
 * on light screens.
 */
public class SystemBars {

    /**
     * Call in onCreate BEFORE setContentView.
     * Applies edge-to-edge layout and sets status bar to transparent
     * with LIGHT icons (white text/icons — for gradient screens).
     */
    public static void transparentLightIcons(Activity activity) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        new WindowInsetsControllerCompat(activity.getWindow(),
                activity.getWindow().getDecorView())
                .setAppearanceLightStatusBars(false); // false = light (white) icons
        activity.getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        activity.getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
    }

    /**
     * Call in onCreate BEFORE setContentView.
     * Sets status bar to sm_background color with DARK icons
     * (for all main app screens).
     */
    public static void backgroundDarkIcons(Activity activity) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), true);
        new WindowInsetsControllerCompat(activity.getWindow(),
                activity.getWindow().getDecorView())
                .setAppearanceLightStatusBars(true); // true = dark icons
    }

    /**
     * Apply top-inset padding to a view so it clears the status bar.
     * Use on the root view or header in edge-to-edge screens.
     */
    public static void applyTopInset(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(v.getPaddingLeft(), top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    /**
     * Apply bottom-inset padding to a view so it clears the navigation bar.
     */
    public static void applyBottomInset(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottom);
            return insets;
        });
    }
}
