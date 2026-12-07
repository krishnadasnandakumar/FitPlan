package com.fitplan.model;

import com.fitplan.interfaces.Timed;

/**
 * SUBCLASS of Exercise that IMPLEMENTS Timed.
 * Calories depend on the yoga style (MET value).
 */
public class Yoga extends Exercise implements Timed {

    private String style;  // "Hatha", "Vinyasa", "Power"
    private int minutes;

    public Yoga(String name, String style, int minutes) {
        super(name, "low");
        if (!Timed.isValidMinutes(minutes)) {
            throw new IllegalArgumentException("Minutes must be between 1 and " + MAX_MINUTES);
        }
        this.style = style;
        this.minutes = minutes;
    }

    private double getMet() {
        switch (style) {
            case "Power":   return 4.0;
            case "Vinyasa": return 3.0;
            default:        return 2.5; // Hatha / anything else
        }
    }

    // METHOD OVERRIDING: Yoga's own calorie formula
    @Override
    public double caloriesBurned(double bodyWeightKg) {
        return metFormula(getMet(), bodyWeightKg, minutes);
    }

    @Override
    public int getMinutes() { return minutes; }

    @Override
    public int getDurationMinutes() { return minutes; }

    @Override
    public String getType() { return "Yoga"; }

    @Override
    public String getDetails() {
        return style + " style, " + formatDuration();
    }
}
