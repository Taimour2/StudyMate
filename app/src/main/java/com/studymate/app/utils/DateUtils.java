package com.studymate.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * All date/time formatting helpers for StudyMate.
 * DESIGN_SPEC section 0 methods are all included here.
 */
public class DateUtils {

    // ---------------------------------------------------------------
    // Legacy helpers (kept for compatibility)
    // ---------------------------------------------------------------

    /** yyyy-MM-dd storage format */
    public static String formatMillis(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(millis));
    }

    /** "Dec 20, 2024" */
    public static String formatDisplay(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(millis));
    }

    /** Header format: "EEEE, MMM d, yyyy" */
    public static String formatHeader(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(new Date(millis));
    }

    /** true if millis is today */
    public static boolean isToday(long millis) {
        Calendar today = Calendar.getInstance();
        Calendar check = Calendar.getInstance();
        check.setTimeInMillis(millis);
        return today.get(Calendar.YEAR)         == check.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == check.get(Calendar.DAY_OF_YEAR);
    }

    /** Midnight of today */
    public static long todayStartMillis() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /** End of today */
    public static long todayEndMillis() {
        return todayStartMillis() + 86_400_000L - 1;
    }

    /** "Good morning" / "Good afternoon" / "Good evening" */
    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    // ---------------------------------------------------------------
    // DESIGN_SPEC section 0 — new helpers
    // ---------------------------------------------------------------

    /**
     * friendlyDue: "Today", "Tomorrow", otherwise "Dec 15"
     */
    public static String friendlyDue(long millis) {
        if (millis <= 0) return "";
        if (isToday(millis)) return "Today";
        if (isTomorrow(millis)) return "Tomorrow";
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(millis));
    }

    /**
     * dueLong: "Today, Dec 16" / "Tomorrow, Dec 17" / "Wed, Dec 15"
     */
    public static String dueLong(long millis) {
        if (millis <= 0) return "";
        String date = new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(millis));
        if (isToday(millis))    return "Today, " + date;
        if (isTomorrow(millis)) return "Tomorrow, " + date;
        String day = new SimpleDateFormat("EEE", Locale.getDefault()).format(new Date(millis));
        return day + ", " + date;
    }

    /**
     * formField: "Dec 16, 2026"
     */
    public static String formField(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(millis));
    }

    /**
     * sessionTime: "Wed, Dec 16 · 8:30 AM"
     */
    public static String sessionTime(long millis) {
        if (millis <= 0) return "";
        String part1 = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new Date(millis));
        String part2 = new SimpleDateFormat("h:mm a",    Locale.getDefault()).format(new Date(millis));
        return part1 + " \u00B7 " + part2;
    }

    /**
     * eyebrowDate: "WEDNESDAY, DEC 16"
     */
    public static String eyebrowDate(long millis) {
        String raw = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(new Date(millis));
        return raw.toUpperCase(Locale.getDefault());
    }

    /**
     * weekRange: "DEC 14\u201320" for the Mon\u2013Sun week containing now
     */
    public static String weekRange() {
        Calendar cal = Calendar.getInstance();
        // Move to Monday
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int diffToMon = (dow == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dow);
        cal.add(Calendar.DAY_OF_MONTH, diffToMon);
        String month = new SimpleDateFormat("MMM", Locale.getDefault())
                .format(cal.getTime()).toUpperCase(Locale.getDefault());
        int start = cal.get(Calendar.DAY_OF_MONTH);
        cal.add(Calendar.DAY_OF_MONTH, 6); // Sunday
        int end = cal.get(Calendar.DAY_OF_MONTH);
        return month + " " + start + "\u2013" + end;
    }

    /**
     * minutesLabel: "2 h 25 min" when >= 60, else "45 min"
     */
    public static String minutesLabel(int minutes) {
        if (minutes >= 60) {
            int h   = minutes / 60;
            int min = minutes % 60;
            return min > 0 ? h + " h " + min + " min" : h + " h";
        }
        return minutes + " min";
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private static boolean isTomorrow(long millis) {
        long tomorrowStart = todayStartMillis() + 86_400_000L;
        long tomorrowEnd   = tomorrowStart      + 86_400_000L - 1;
        return millis >= tomorrowStart && millis <= tomorrowEnd;
    }
}
