package com.mcsrelobot.util;

import java.util.Locale;

/** Formats MCSR Ranked millisecond durations for chat. */
public final class TimeUtil {

    private TimeUtil() {
    }

    /** e.g. 800_000 → "13:20"; 3_800_000 → "1:03:20"; null → "N/A". */
    public static String formatTime(Long millis) {
        if (millis == null) {
            return "N/A";
        }
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    /** e.g. 1_138_000 → "18:58.0"; null → "N/A". Used for averages. */
    public static String formatTimeWithTenths(Long millis) {
        if (millis == null) {
            return "N/A";
        }
        long tenths = (millis % 1000) / 100;
        return formatTime(millis) + "." + tenths;
    }

    /** e.g. 52.94 → "52.9". */
    public static String formatPercent(double value) {
        return String.format(Locale.US, "%.1f", value);
    }
}
