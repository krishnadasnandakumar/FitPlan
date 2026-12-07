package com.fitplan.model;

import com.fitplan.interfaces.Timed;

/**
 * SUBCLASS of Exercise that also IMPLEMENTS the Timed interface.
 * e.g. Running, Cycling, Swimming.
 */
public class Cardio extends Exercise implements Timed {

    protected int minutes;

    public Cardio(String name, String intensity, int minutes) {
        super(name, intensity);        // calls Exercise's constructor
        if (!Timed.isValidMinutes(minutes)) {   // static interface method
            throw new IllegalArgumentException("Minutes must be between 1 and " + MAX_MINUTES);
        }
        this.minutes = minutes;
    }

    // METHOD OVERRIDING: Cardio's own calorie formula (MET 8)
    @Override
    public double caloriesBurned(double bodyWeightKg) {
        return metFormula(8.0, bodyWeightKg, minutes) * intensityFactor();
    }

    @Override
    public int getMinutes() { return minutes; }          // from Timed

    @Override
    public int getDurationMinutes() { return minutes; }  // from Exercise

    @Override
    public String getType() { return "Cardio"; }

    @Override
    public String getDetails() {
        return formatDuration() + ", " + intensity + " intensity"; // default method from Timed
    }
}
