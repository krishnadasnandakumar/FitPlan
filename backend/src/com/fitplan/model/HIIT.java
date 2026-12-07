package com.fitplan.model;

/**
 * MULTILEVEL INHERITANCE: Exercise -> Cardio -> HIIT.
 * HIIT is cardio done in short intense rounds, so it reuses Cardio's
 * formula with super.caloriesBurned() and adds an "afterburn" bonus.
 */
public class HIIT extends Cardio {

    public static final int MAX_ROUNDS = 50;

    private int rounds;

    public HIIT(String name, int minutes, int rounds) {
        super(name, "high", minutes);  // HIIT is always high intensity
        if (rounds < 1 || rounds > MAX_ROUNDS) {
            throw new IllegalArgumentException("Rounds must be between 1 and " + MAX_ROUNDS);
        }
        this.rounds = rounds;
    }

    public int getRounds() { return rounds; }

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
