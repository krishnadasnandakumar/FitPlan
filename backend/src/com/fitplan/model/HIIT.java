package com.fitplan.model;

/**
 * MULTILEVEL INHERITANCE: Exercise -> Cardio -> HIIT.
 * HIIT is cardio done in short intense rounds, so it reuses Cardio's
 * formula with super.caloriesBurned() and adds an "afterburn" bonus.
 */
public class HIIT extends Cardio {

    private int rounds;

    public HIIT(String name, int minutes, int rounds) {
        super(name, "high", minutes);  // HIIT is always high intensity
        this.rounds = rounds;
    }

    @Override
    public double caloriesBurned(double bodyWeightKg) {
        double base = super.caloriesBurned(bodyWeightKg); // reuse parent's calculation
        return base * 1.15;                              // +15% afterburn effect
    }

    @Override
    public String getType() { return "HIIT"; }

    @Override
    public String getDetails() {
        return rounds + " rounds, " + super.getDetails();
    }
}
