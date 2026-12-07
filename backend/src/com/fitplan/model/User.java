package com.fitplan.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One person training: their Profile (name, weight, goal...) and their own workouts.
 * A browser's Account can hold several Users, so a family or friends can share
 * one device and still keep separate workouts.
 *
 * COMPOSITION: a User HAS a Profile and HAS a list of Workouts.
 */
public class User {

    private static int nextId = 1;

    private final int id;
    private Profile profile;
    private final List<Workout> workouts = new ArrayList<Workout>();

    public User(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("User needs a profile");
        }
        this.id = nextId++;
        this.profile = profile;
    }

    // OVERLOADED constructor: nothing known yet -> default body weight only
    public User() {
        this(new Profile(Exercise.DEFAULT_BODY_WEIGHT));
    }

    public int getId() { return id; }
    public Profile getProfile() { return profile; }
    public List<Workout> getWorkouts() { return workouts; }

    /** New profile -> every workout's calories now use the new body weight. */
    public void setProfile(Profile p) {
        this.profile = p;
        for (Workout w : workouts) {
            w.setBodyWeightKg(p.getWeightKg());
        }
    }

    /** Only searches THIS user's workouts, so nobody can reach someone else's. */
    public Workout findWorkout(int workoutId) {
        for (Workout w : workouts) {
            if (w.getId() == workoutId) {
                return w;
            }
        }
        throw new IllegalArgumentException("No workout with id " + workoutId);
    }
}
