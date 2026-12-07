package com.fitplan;

import com.fitplan.model.*;
import com.fitplan.server.ApiServer;
import com.fitplan.service.WorkoutService;

import java.io.File;

/**
 * ENTRY POINT of the program.
 * 1. Creates a sample workout and prints it to the console (pure OOP demo).
 * 2. Starts the web server so the frontend can use it.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        WorkoutService service = new WorkoutService();

        // Sample workout so the app isn't empty on first run
        Workout fullBody = service.createWorkout("Full Body Monday", 72);

        // Array of SUPERCLASS references holding SUBCLASS objects
        Exercise[] sample = {
                new Cardio("Treadmill Run", "medium", 20),
                new Strength("Bench Press", "high", 4, 10, 50),
                new Strength("Push-ups", 3, 15),                 // overloaded constructor
                new HIIT("Burpee Circuit", 12, 6),
                new Yoga("Cool-down Stretch", "Hatha", 15)
        };

        System.out.println("=== " + fullBody.getName() + " ===");
        for (Exercise e : sample) {
            fullBody.addExercise(e);
            // toString() and caloriesBurned() are overridden -> each prints differently
            System.out.printf("%-45s %6.1f kcal%n", e, e.caloriesBurned(fullBody.getBodyWeightKg()));
        }
        System.out.printf("TOTAL: %.0f kcal in %d minutes%n%n",
                fullBody.getTotalCalories(), fullBody.getTotalMinutes());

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
