package com.fitplan.interfaces;

/**
 * INTERFACE for exercises measured by SETS and REPS (Strength).
 */
public interface RepBased {

    int getSets();
    int getReps();

    default int getTotalReps() {
        return getSets() * getReps();
    }
}
