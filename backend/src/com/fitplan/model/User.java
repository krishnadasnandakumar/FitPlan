package com.fitplan.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One person using FitPlan. There is no login: the browser keeps the user's
 * random id in a cookie, and the server keeps one User object per id.
 *
 * COMPOSITION: a User HAS a Profile and HAS a list of Workouts.
 */
public class User {

    private final String id;
    private Profile profile;
    private final List<Workout> workouts = new ArrayList<Workout>();

    public User(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("User needs an id");
        }
        this.id = id;
        this.profile = new Profile(Exercise.DEFAULT_BODY_WEIGHT);
    }

    public String getId() { return id; }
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
