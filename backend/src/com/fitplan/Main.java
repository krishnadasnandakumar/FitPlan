package com.fitplan;

import com.fitplan.model.*;
import com.fitplan.server.ApiServer;
import com.fitplan.service.WorkoutService;
import com.fitplan.storage.WorkoutStore;

import java.io.File;

/**
 * ENTRY POINT of the program.
 * 1. Loads saved workouts from data/workouts.txt (or creates a sample workout
 *    on the very first run) and prints them to the console (pure OOP demo).
 * 2. Starts the web server so the frontend can use it.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        WorkoutService service = new WorkoutService();
        WorkoutStore store = new WorkoutStore(new File("data", "workouts.txt"));
        int loaded = service.useStore(store);   // also saves after every change from now on

        if (loaded > 0) {
            System.out.println("Loaded " + loaded + " workout(s) from " + store.getFile().getAbsolutePath());
            System.out.println(service.getProfile() + "\n");
            for (Workout w : service.getAllWorkouts()) {
                printWorkout(w);
            }
        } else {
            createSample(service);
        }
        startServer(service, args);
    }

    /** Sample workout so the app isn't empty on first run. */
    private static void createSample(WorkoutService service) {
        service.updateProfile(new Profile(72));   // only a weight until the user fills in the rest
        Workout fullBody = service.createWorkout("Full Body Monday");

        // Array of SUPERCLASS references holding SUBCLASS objects
        Exercise[] sample = {
                new Cardio("Treadmill Run", "medium", 20),
                new Strength("Bench Press", "high", 4, 10, 50),
                new Strength("Push-ups", 3, 15),                 // overloaded constructor
                new HIIT("Burpee Circuit", 12, 6),
                new Yoga("Cool-down Stretch", "Hatha", 15)
        };

        for (Exercise e : sample) {
            service.addExercise(fullBody.getId(), e);
        }
        printWorkout(fullBody);
    }

    private static void printWorkout(Workout w) {
        System.out.println("=== " + w.getName() + " ===");
        for (Exercise e : w.getExercises()) {
            // toString() and caloriesBurned() are overridden -> each prints differently
            System.out.printf("%-45s %6.1f kcal%n", e, e.caloriesBurned(w.getBodyWeightKg()));
        }
        System.out.printf("TOTAL: %.0f kcal in %d minutes%n%n", w.getTotalCalories(), w.getTotalMinutes());
    }

    private static void startServer(WorkoutService service, String[] args) throws Exception {
        // Port: command-line argument > PORT environment variable (used by hosting sites) > 8080
        int port = 8080;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        } else if (System.getenv("PORT") != null) {
            port = Integer.parseInt(System.getenv("PORT"));
        }
        File frontend = new File("../frontend");          // when run from backend/
        if (!frontend.isDirectory()) frontend = new File("frontend");
        try {
            new ApiServer(service, frontend, port).start();
        } catch (java.net.BindException e) {
            System.out.println("Port " + port + " is already in use. Close the other FitPlan window,");
            System.out.println("or run on another port:  java -cp out com.fitplan.Main 8081");
        }
    }
}
