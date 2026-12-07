package com.fitplan.service;

import com.fitplan.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic: stores workouts and creates exercises.
 * The web server calls this class; this class never deals with HTTP.
 */
public class WorkoutService {

    private final List<Workout> workouts = new ArrayList<Workout>();

    public Workout createWorkout(String name, double bodyWeightKg) {
        Workout w = new Workout(name, bodyWeightKg);
        workouts.add(w);
        return w;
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
    }

    /**
     * FACTORY METHOD: the return type is the SUPERCLASS Exercise,
     * but the object created is a SUBCLASS (upcasting).
     */
    public Exercise createExercise(String type, String name, String intensity, int minutes,
                                   int sets, int reps, double weightLifted, String style, int rounds) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Exercise needs a name");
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
        return e;
    }

    public void removeExercise(int workoutId, int exerciseId) {
        findWorkout(workoutId).removeExercise(exerciseId);
    }

    public List<Workout> getAllWorkouts() {
        return workouts;
    }
}
