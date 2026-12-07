package com.fitplan;

import com.fitplan.model.*;
import com.fitplan.server.ApiServer;
import com.fitplan.service.WorkoutService;
import com.fitplan.storage.WorkoutStore;

import java.io.File;

/**
 * ENTRY POINT of the program.
 * 1. Loads every user's saved profile and workouts from data/workouts.txt.
 * 2. Prints a sample workout to the console (pure OOP demo).
 * 3. Starts the web server so the frontend can use it.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        WorkoutService service = new WorkoutService();
        WorkoutStore store = new WorkoutStore(new File("data", "workouts.txt"));
        int loaded = service.useStore(store);   // also saves after every change from now on
        System.out.println("Loaded " + loaded + " account(s) from " + store.getFile().getAbsolutePath() + "\n");

        // Console demo: a throwaway profile (not stored) with the sample workout every new browser gets
        User demo = new User();
        service.addSampleWorkout(demo);
        printWorkout(demo.getWorkouts().get(0));

        startServer(service, args);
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
