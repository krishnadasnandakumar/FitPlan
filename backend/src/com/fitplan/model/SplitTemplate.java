package com.fitplan.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A premade training split, e.g. Push Pull Legs: a few workout days, each with
 * ready-made exercises. Adding a split to a profile turns every day into a Workout.
 *
 * Each exercise is stored as a Supplier (a LAMBDA such as
 * () -> new Strength("Bench Press", "high", 4, 8, 40)), so every time the split
 * is used it builds NEW exercise objects: two people never share one object.
 */
public class SplitTemplate {

    private final String key;           // used in URLs, e.g. "ppl"
    private final String name;          // "Push Pull Legs"
    private final String code;          // short label for the cover, e.g. "PPL"
    private final String description;
    private final Goal goal;            // the goal this split suits best
    private final List<Day> days = new ArrayList<Day>();

    public SplitTemplate(String key, String name, String code, String description, Goal goal) {
        this.key = key;
        this.name = name;
        this.code = code;
        this.description = description;
        this.goal = goal;
    }

    /** Adds a day and returns it, so the exercises can be chained on. */
    public Day day(String name) {
        Day d = new Day(name);
        days.add(d);
        return d;
    }

    public String getKey() { return key; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getDescription() { return description; }
    public Goal getGoal() { return goal; }
    public List<Day> getDays() { return days; }

    /**
     * STATIC NESTED CLASS: one day of the split. It only makes sense inside a
     * SplitTemplate, so it lives inside it.
     */
    public static class Day {
        private final String name;
        private final List<Supplier<Exercise>> exercises = new ArrayList<Supplier<Exercise>>();

        public Day(String name) { this.name = name; }

        /** Returns this, so calls can be chained: day("Push").add(...).add(...) */
        public Day add(Supplier<Exercise> exercise) {
            exercises.add(exercise);
            return this;
        }

        public String getName() { return name; }

        /** Builds a fresh Workout for this day: new Exercise objects every time. */
        public Workout build(double bodyWeightKg) {
            Workout w = new Workout(name, bodyWeightKg);
            for (Supplier<Exercise> s : exercises) {
                w.addExercise(s.get());
            }
            return w;
        }
    }
}
