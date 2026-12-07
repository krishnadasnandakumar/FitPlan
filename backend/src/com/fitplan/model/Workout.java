package com.fitplan.model;

import com.fitplan.interfaces.Timed;

import java.util.ArrayList;
import java.util.List;

/**
 * A workout = a named list of exercises for a person of some body weight.
 * It only knows about the ABSTRACT type Exercise, so it works with Cardio,
 * Strength, Yoga, HIIT or any future subclass without changes (POLYMORPHISM).
 */
public class Workout {

    private static int nextId = 1;

    private final int id;
    private String name;
    private double bodyWeightKg;
    private final List<Exercise> exercises = new ArrayList<Exercise>();

    public Workout(String name, double bodyWeightKg) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Workout needs a name");
        }
        checkBodyWeight(bodyWeightKg);
        this.id = nextId++;
        this.name = name;
        this.bodyWeightKg = bodyWeightKg;
    }

    // OVERLOADED constructor: weight not given -> use default
    public Workout(String name) {
        this(name, Exercise.DEFAULT_BODY_WEIGHT);
    }

    /** Shared by Workout and Profile so the limit is written only once. */
    public static void checkBodyWeight(double kg) {
        if (kg < 20 || kg > 300) {
            throw new IllegalArgumentException("Body weight must be between 20 and 300 kg");
        }
    }

    /** Called when the profile weight changes, so the calories follow it. */
    public void setBodyWeightKg(double kg) {
        checkBodyWeight(kg);
        this.bodyWeightKg = kg;
    }

    public void addExercise(Exercise e) {
        exercises.add(e);
    }

    public void removeExercise(int exerciseId) {
        for (int i = 0; i < exercises.size(); i++) {
            if (exercises.get(i).getId() == exerciseId) {
                exercises.remove(i);
                return;
            }
        }
        throw new IllegalArgumentException("No exercise with id " + exerciseId);
    }

    /** Swaps an exercise for an edited copy, keeping its place in the list. */
    public void replaceExercise(int exerciseId, Exercise updated) {
        for (int i = 0; i < exercises.size(); i++) {
            if (exercises.get(i).getId() == exerciseId) {
                exercises.set(i, updated);
                return;
            }
        }
        throw new IllegalArgumentException("No exercise with id " + exerciseId);
    }

    /**
     * RUNTIME POLYMORPHISM: e.caloriesBurned(...) runs Cardio's, Strength's,
     * Yoga's or HIIT's version depending on the actual object.
     */
    public double getTotalCalories() {
        double total = 0;
        for (Exercise e : exercises) {
            total += e.caloriesBurned(bodyWeightKg);
        }
        return total;
    }

    public int getTotalMinutes() {
        int total = 0;
        for (Exercise e : exercises) {
            total += e.getDurationMinutes();
        }
        return total;
    }

    /** Uses "instanceof" to find exercises that implement the Timed interface. */
    public int getTimedCount() {
        int count = 0;
        for (Exercise e : exercises) {
            if (e instanceof Timed) {
                count++;
            }
        }
        return count;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getBodyWeightKg() { return bodyWeightKg; }
    public List<Exercise> getExercises() { return exercises; }
}
