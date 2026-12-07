package com.fitplan.interfaces;

/**
 * INTERFACE for exercises measured by TIME (Cardio, Yoga, HIIT).
 * Shows: interface constant, abstract method, default method, static method.
 */
public interface Timed {

    int MAX_MINUTES = 180; // interface variables are automatically public static final

    int getMinutes(); // automatically public abstract -> implementing class must define it

    // DEFAULT method: implementing classes get this for free (can override if they want)
    default String formatDuration() {
        int m = getMinutes();
        return m >= 60 ? (m / 60) + "h " + (m % 60) + "m" : m + " min";
    }

    // STATIC method: called on the interface itself -> Timed.isValidMinutes(30)
    static boolean isValidMinutes(int minutes) {
        return minutes > 0 && minutes <= MAX_MINUTES;
    }
}
