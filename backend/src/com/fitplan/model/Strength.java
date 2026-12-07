package com.fitplan.model;

import com.fitplan.interfaces.RepBased;

/**
 * SUBCLASS of Exercise measured by sets and reps (NOT Timed).
 * e.g. Bench Press, Squats, Deadlift.
 */
public class Strength extends Exercise implements RepBased {

    private static final int SECONDS_PER_REP = 4;
    private static final int REST_SECONDS_PER_SET = 60;
    public static final int MAX_SETS = 20;
    public static final int MAX_REPS = 100;
    public static final double MAX_WEIGHT_KG = 500;

    private int sets;
    private int reps;
    private double weightLifted; // kg

    public Strength(String name, String intensity, int sets, int reps, double weightLifted) {
        super(name, intensity);
        if (sets < 1 || sets > MAX_SETS) {
            throw new IllegalArgumentException("Sets must be between 1 and " + MAX_SETS);
        }
        if (reps < 1 || reps > MAX_REPS) {
            throw new IllegalArgumentException("Reps must be between 1 and " + MAX_REPS);
        }
        if (weightLifted < 0 || weightLifted > MAX_WEIGHT_KG) {
            throw new IllegalArgumentException("Weight lifted must be between 0 and " + (int) MAX_WEIGHT_KG + " kg");
        }
        this.sets = sets;
        this.reps = reps;
        this.weightLifted = weightLifted;
    }

    // OVERLOADED constructor: bodyweight exercise (push-ups, pull-ups) -> 0 kg lifted
    public Strength(String name, int sets, int reps) {
        this(name, "medium", sets, reps, 0);
    }

    // Duration is CALCULATED from sets/reps because strength isn't measured by time
    @Override
    public int getDurationMinutes() {
        int seconds = getTotalReps() * SECONDS_PER_REP + sets * REST_SECONDS_PER_SET;
        return Math.max(1, (int) Math.round(seconds / 60.0));
    }

    // METHOD OVERRIDING: MET 5 for lifting + a small bonus for the weight moved
    @Override
    public double caloriesBurned(double bodyWeightKg) {
        double base = metFormula(5.0, bodyWeightKg, getDurationMinutes()) * intensityFactor();
        double volumeBonus = getTotalReps() * weightLifted * 0.002;
        return base + volumeBonus;
    }

    public double getWeightLifted() { return weightLifted; }

    @Override
    public int getSets() { return sets; }

    @Override
    public int getReps() { return reps; }

    @Override
    public String getType() { return "Strength"; }

    @Override
    public String getDetails() {
        String load = weightLifted > 0 ? " @ " + weightLifted + " kg" : " (bodyweight)";
        return sets + " x " + reps + " reps" + load;
    }
}
