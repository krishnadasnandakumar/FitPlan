package com.fitplan.model;

/**
 * ABSTRACT SUPERCLASS for every exercise.
 * You cannot write "new Exercise(...)" - only its subclasses can be created.
 *
 * Shows: abstract class, abstract methods, encapsulation, static members,
 * constructor overloading with this(...), final method, method overloading.
 */
public abstract class Exercise {

    public static final double DEFAULT_BODY_WEIGHT = 70.0; // kg, used when weight not given
    private static int nextId = 1;   // STATIC: one copy shared by all Exercise objects
    private static int totalCreated = 0;

    private final int id;            // FINAL: set once in constructor, never changes
    protected String name;           // PROTECTED: subclasses can access directly
    protected String intensity;      // "low", "medium" or "high"
    private String description = ""; // optional: how to do it, cues, notes

    public static final int MAX_DESCRIPTION = 200;

    // Main constructor
    public Exercise(String name, String intensity) {
        this.id = nextId++;          // "this" refers to the current object
        this.name = name;
        setIntensity(intensity);
        totalCreated++;
    }

    // OVERLOADED constructor: no intensity given -> calls the main one with "medium"
    public Exercise(String name) {
        this(name, "medium");
    }

    // ---------- ABSTRACT methods: every subclass MUST override these ----------

    /** Calories burned by a person of the given body weight (kg). */
    public abstract double caloriesBurned(double bodyWeightKg);

    /** How long this exercise takes, in minutes. */
    public abstract int getDurationMinutes();

    /** "Cardio", "Strength", "Yoga", ... */
    public abstract String getType();

    /** Short description, e.g. "3 x 12 reps @ 40 kg". */
    public abstract String getDetails();

    // ---------- METHOD OVERLOADING: same name, different parameters ----------

    /** No weight given -> use the default body weight. */
    public double caloriesBurned() {
        return caloriesBurned(DEFAULT_BODY_WEIGHT);
    }

    // ---------- Helper used by subclasses ----------

    /** Standard fitness formula: calories = MET x weight(kg) x time(hours). */
    protected double metFormula(double met, double bodyWeightKg, double minutes) {
        return met * bodyWeightKg * (minutes / 60.0);
    }

    /** Multiplier based on intensity (low = 0.8, medium = 1.0, high = 1.25). */
    protected double intensityFactor() {
        if (intensity.equals("low")) return 0.8;
        if (intensity.equals("high")) return 1.25;
        return 1.0;
    }

    // ---------- Getters / setters (ENCAPSULATION) ----------

    public final int getId() { return id; } // FINAL method: subclasses cannot override

    public String getName() { return name; }
    public String getIntensity() { return intensity; }

    public void setIntensity(String intensity) {
        if (intensity == null || intensity.isEmpty()) {
            intensity = "medium";
        }
        if (!intensity.equals("low") && !intensity.equals("medium") && !intensity.equals("high")) {
            throw new IllegalArgumentException("Intensity must be low, medium or high");
        }
        this.intensity = intensity;
    }

    public String getDescription() { return description; }

    /** Optional text, so it is set with a setter instead of in every constructor. */
    public void setDescription(String text) {
        text = text == null ? "" : text.trim();
        if (text.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Description is too long (max " + MAX_DESCRIPTION + " characters)");
        }
        this.description = text;
    }

    public static int getTotalCreated() { return totalCreated; }

    // Overriding toString() from java.lang.Object (every class extends Object)
    @Override
    public String toString() {
        return getType() + ": " + name + " (" + getDetails() + ")";
    }
}
