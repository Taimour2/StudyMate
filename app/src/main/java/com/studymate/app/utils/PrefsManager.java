package com.studymate.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Wraps SharedPreferences so the rest of the app never hard-codes keys
public class PrefsManager {

    private static final String FILE_NAME          = "studymate_prefs";
    private static final String KEY_LOGGED_IN      = "is_logged_in";
    private static final String KEY_USER_NAME      = "user_name";
    private static final String KEY_USER_EMAIL     = "user_email";
    private static final String KEY_USER_UID       = "user_uid";
    private static final String KEY_DAILY_GOAL     = "daily_goal_minutes";
    private static final String KEY_DARK_MODE      = "dark_mode";
    private static final String KEY_FOCUS_MINUTES  = "focus_minutes";
    private static final String KEY_MEMBER_SINCE   = "member_since";
    private static final String KEY_QUICK_NOTES    = "quick_notes";
    private static final String KEY_LOCAL_LOGS     = "local_study_logs";

    private final SharedPreferences prefs;

    // Constructor: get (or create) the shared prefs file
    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    // --- Session ---
    public void setLoggedIn(boolean value)   { prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply(); }
    public boolean isLoggedIn()              { return prefs.getBoolean(KEY_LOGGED_IN, false); }

    public void setUserName(String name)     { prefs.edit().putString(KEY_USER_NAME, name).apply(); }
    public String getUserName()              { return prefs.getString(KEY_USER_NAME, ""); }

    public void setUserEmail(String email)   { prefs.edit().putString(KEY_USER_EMAIL, email).apply(); }
    public String getUserEmail()             { return prefs.getString(KEY_USER_EMAIL, ""); }

    public void setUserUid(String uid)       { prefs.edit().putString(KEY_USER_UID, uid).apply(); }
    public String getUserUid()               { return prefs.getString(KEY_USER_UID, ""); }

    public void setMemberSince(long millis)  { prefs.edit().putLong(KEY_MEMBER_SINCE, millis).apply(); }
    public long getMemberSince()             { return prefs.getLong(KEY_MEMBER_SINCE, 0L); }

    // --- Settings ---
    public void setDailyGoalMinutes(int min) { prefs.edit().putInt(KEY_DAILY_GOAL, min).apply(); }
    public int  getDailyGoalMinutes()        { return prefs.getInt(KEY_DAILY_GOAL, 120); }

    public void setDarkMode(boolean on)      { prefs.edit().putBoolean(KEY_DARK_MODE, on).apply(); }
    public boolean isDarkMode()              { return prefs.getBoolean(KEY_DARK_MODE, false); }

    public void setFocusMinutes(int min)     { prefs.edit().putInt(KEY_FOCUS_MINUTES, min).apply(); }
    public int  getFocusMinutes()            { return prefs.getInt(KEY_FOCUS_MINUTES, 25); }

    // --- Quick Notes Feature ---
    public void setQuickNotes(String notes)  { prefs.edit().putString(KEY_QUICK_NOTES, notes).apply(); }
    public String getQuickNotes()            { return prefs.getString(KEY_QUICK_NOTES, ""); }

    // --- Local Study Logs Fallback ---
    public void setLocalLogsJson(String json){ prefs.edit().putString(KEY_LOCAL_LOGS, json).apply(); }
    public String getLocalLogsJson()         { return prefs.getString(KEY_LOCAL_LOGS, "[]"); }

    /** Returns current Firebase UID, or stored local UID, or "local_user" fallback */
    public String getEffectiveUid() {
        try {
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            if (u != null && u.getUid() != null && !u.getUid().trim().isEmpty()) {
                return u.getUid();
            }
        } catch (Exception ignored) {}
        String storedUid = getUserUid();
        if (storedUid != null && !storedUid.trim().isEmpty()) return storedUid;
        return "local_user";
    }

    // Clear only session data on logout (keep settings)
    public void clearSession() {
        prefs.edit()
                .remove(KEY_LOGGED_IN)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_USER_UID)
                .remove(KEY_MEMBER_SINCE)
                .apply();
    }
}
