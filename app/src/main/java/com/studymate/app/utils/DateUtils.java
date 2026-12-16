package com.studymate.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Helper methods for date formatting and comparison
public class DateUtils {

    private static final String FORMAT_DATE = "yyyy-MM-dd";
    private static final String FORMAT_DISPLAY = "MMM d, yyyy";
    private static final String FORMAT_HEADER = "EEEE, MMM d";

    // Format epoch millis to storage format "yyyy-MM-dd"
    public static String formatMillis(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DATE, Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    // Format epoch millis to a readable display string "Dec 20, 2024"
    public static String formatDisplay(long millis) {
        if (millis <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DISPLAY, Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    // Format millis for the home header "Wednesday, Dec 16"
    public static String formatHeader(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_HEADER, Locale.getDefault());
        return sdf.format(new Date(millis)).toUpperCase(Locale.getDefault());
    }

    // Return true if the given millis falls on today's calendar date
    public static boolean isToday(long millis) {
        Calendar today = Calendar.getInstance();
        Calendar check = Calendar.getInstance();
        check.setTimeInMillis(millis);
        return today.get(Calendar.YEAR)         == check.get(Calendar.YEAR)
                && today.get(Calendar.DAY_OF_YEAR) == check.get(Calendar.DAY_OF_YEAR);
    }

    // Return midnight (start of day) millis for today
    public static long todayStartMillis() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    // Return end-of-day millis for today
    public static long todayEndMillis() {
        return todayStartMillis() + 86_400_000L - 1;
    }

    // Return greeting based on hour: Good morning / afternoon / evening
    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }
}
