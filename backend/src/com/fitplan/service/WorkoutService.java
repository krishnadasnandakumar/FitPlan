package com.fitplan.service;

import com.fitplan.model.*;
import com.fitplan.storage.WorkoutStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic: stores workouts and creates exercises.
 * The web server calls this class; this class never deals with HTTP.
 */
public class WorkoutService {

    public static final int MAX_NAME_LENGTH = 60;

    private final List<Workout> workouts = new ArrayList<Workout>();
    private WorkoutStore store; // null = keep everything in memory only
    private Profile profile;    // null until set (then getProfile() gives a default)

    /**
     * Loads saved workouts from the store, then saves to it after every change.
     * @return how many workouts were loaded
     */
    public int useStore(WorkoutStore store) throws IOException {
        int loaded = store.loadInto(this);   // load first, so loading doesn't trigger saves
        if (profile == null && !workouts.isEmpty()) {
            // older save file without a profile: keep the weight the workouts used
            updateProfile(new Profile(workouts.get(0).getBodyWeightKg()));
        }
        this.store = store;
        return loaded;
    }

    /** Writes everything to the file. A failed save is reported but never crashes the app. */
    private void save() {
        if (store == null) return;
        try {
            store.save(profile, workouts);
        } catch (IOException e) {
            System.out.println("Could not save workouts: " + e.getMessage());
        }
    }

    // ===================== profile =====================

    public Profile getProfile() {
        return profile != null ? profile : new Profile(Exercise.DEFAULT_BODY_WEIGHT);
    }

    /** Replaces the profile. Every workout now uses the new body weight for its calories. */
    public Profile updateProfile(Profile p) {
        this.profile = p;
        for (Workout w : workouts) {
            w.setBodyWeightKg(p.getWeightKg());
        }
        save();
        return p;
    }

    // ===================== workouts =====================

    /** OVERLOADED: no weight given -> use the profile's body weight. */
    public Workout createWorkout(String name) {
        return createWorkout(name, getProfile().getWeightKg());
    }

    public Workout createWorkout(String name, double bodyWeightKg) {
        checkName(name, "Workout");
        Workout w = new Workout(name, bodyWeightKg);
        workouts.add(w);
        save();
        return w;
    }

    private static void checkName(String name, String what) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException(what + " needs a name");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(what + " name is too long (max " + MAX_NAME_LENGTH + " characters)");
        }
    }

    public Workout findWorkout(int id) {
        for (Workout w : workouts) {
            if (w.getId() == id) {
                return w;
            }
        }
        throw new IllegalArgumentException("No workout with id " + id);
    }

    public void deleteWorkout(int id) {
        workouts.remove(findWorkout(id));
        save();
    }

    /**
     * FACTORY METHOD: the return type is the SUPERCLASS Exercise,
     * but the object created is a SUBCLASS (upcasting).
     */
    public Exercise createExercise(String type, String name, String intensity, int minutes,
                                   int sets, int reps, double weightLifted, String style, int rounds) {
        checkName(name, "Exercise");
        if (type == null) {
            throw new IllegalArgumentException("Choose an exercise type");
        }
        switch (type) {
            case "cardio":
                return new Cardio(name, intensity, minutes);
            case "hiit":
                return new HIIT(name, minutes, rounds);
            case "strength":
                // weightLifted = 0 means a bodyweight exercise (push-ups, pull-ups)
                return new Strength(name, intensity, sets, reps, Math.max(0, weightLifted));
            case "yoga":
                return new Yoga(name, style, minutes);
            default:
                throw new IllegalArgumentException("Unknown exercise type: " + type);
        }
    }

    public Exercise addExercise(int workoutId, Exercise e) {
        findWorkout(workoutId).addExercise(e);
        save();
        return e;
    }

    /** Edit = build a new exercise from the form and put it where the old one was. */
    public Exercise updateExercise(int workoutId, int exerciseId, Exercise updated) {
        findWorkout(workoutId).replaceExercise(exerciseId, updated);
        save();
        return updated;
    }

    public void removeExercise(int workoutId, int exerciseId) {
        findWorkout(workoutId).removeExercise(exerciseId);
        save();
    }

    public List<Workout> getAllWorkouts() {
        return workouts;
    }
}
