package com.fitplan.service;

import com.fitplan.model.*;
import com.fitplan.storage.WorkoutStore;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Business logic: keeps every account (browser), its profiles and their workouts,
 * and creates exercises.
 * The web server calls this class; this class never deals with HTTP.
 */
public class WorkoutService {

    public static final int MAX_NAME_LENGTH = 60;
    public static final int MAX_ACCOUNTS = 500;

    /**
     * cookie id -> Account. A LinkedHashMap in ACCESS ORDER keeps the most recently
     * used account last; removeEldestEntry() drops the least recently used one once
     * there are more than MAX_ACCOUNTS, so the server's memory and save file stay small.
     * (An ANONYMOUS INNER CLASS that overrides a method of LinkedHashMap.)
     */
    private final Map<String, Account> accounts = new LinkedHashMap<String, Account>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Account> eldest) {
            return size() > MAX_ACCOUNTS;
        }
    };

    private final SecureRandom random = new SecureRandom();
    private WorkoutStore store; // null = keep everything in memory only

    /**
     * Loads saved accounts from the store, then saves to it after every change.
     * @return how many accounts were loaded
     */
    public int useStore(WorkoutStore store) throws IOException {
        int loaded = store.loadInto(this);   // load first, so loading doesn't trigger saves
        this.store = store;
        return loaded;
    }

    /** Writes everything to the file. A failed save is reported but never crashes the app. */
    private void save() {
        if (store == null) return;
        try {
            store.save(accounts.values());
        } catch (IOException e) {
            System.out.println("Could not save workouts: " + e.getMessage());
        }
    }

    // ===================== accounts (one per browser) =====================

    /** A random id that can't be guessed: 16 random bytes as 32 hex characters. */
    public String newAccountId() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static boolean isValidAccountId(String id) {
        return id != null && id.matches("[0-9a-f]{32}");
    }

    public Account findAccount(String id) {
        return accounts.get(id);
    }

    /** Used by the loader: an empty account with a known id. */
    public Account addAccount(String id) {
        Account a = new Account(id);
        accounts.put(id, a);
        return a;
    }

    /** A brand-new browser: one profile with a sample workout, so the page isn't empty. */
    public Account createAccount(String id) {
        Account a = addAccount(id);
        addSampleWorkout(a.getActiveUser());
        save();
        return a;
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    // ===================== profiles inside an account =====================

    /** A new person on this browser: starts with no workouts and becomes the active profile. */
    public User createProfile(Account a, Profile p) {
        if (p.getName().isEmpty()) {
            throw new IllegalArgumentException("Give the new profile a name");
        }
        User u = a.addUser(new User(p));
        a.switchTo(u.getId());
        save();
        return u;
    }

    public User switchProfile(Account a, int userId) {
        User u = a.switchTo(userId);
        save();   // remember the active profile across restarts
        return u;
    }

    public void deleteProfile(Account a, int userId) {
        a.removeUser(userId);
        save();
    }

    /** The sample workout every new user starts with. */
    public void addSampleWorkout(User u) {
        Workout fullBody = new Workout("Full Body Monday", u.getProfile().getWeightKg());

        // Array of SUPERCLASS references holding SUBCLASS objects
        Exercise[] sample = {
                new Cardio("Treadmill Run", "medium", 20),
                new Strength("Bench Press", "high", 4, 10, 50),
                new Strength("Push-ups", 3, 15),                 // overloaded constructor
                new HIIT("Burpee Circuit", 12, 6),
                new Yoga("Cool-down Stretch", "Hatha", 15)
        };
        for (Exercise e : sample) {
            fullBody.addExercise(TemplateCatalog.cue(e));   // with its form cue as the description
        }
        u.getWorkouts().add(fullBody);
    }

    // ===================== profile =====================

    public Profile updateProfile(User u, Profile p) {
        u.setProfile(p);
        save();
        return p;
    }

    // ===================== workouts =====================

    /** OVERLOADED: no weight given -> use the user's profile weight. */
    public Workout createWorkout(User u, String name) {
        return createWorkout(u, name, u.getProfile().getWeightKg());
    }

    public Workout createWorkout(User u, String name, double bodyWeightKg) {
        checkName(name, "Workout");
        Workout w = new Workout(name, bodyWeightKg);
        u.getWorkouts().add(w);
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

    /** Adds every day of a premade split to the user as a new workout. */
    public List<Workout> addTemplate(User u, String key) {
        SplitTemplate t = TemplateCatalog.find(key);
        List<Workout> added = new ArrayList<Workout>();
        for (SplitTemplate.Day day : t.getDays()) {
            Workout w = day.build(u.getProfile().getWeightKg());
            u.getWorkouts().add(w);
            added.add(w);
        }
        save();
        return added;
    }

    public void deleteWorkout(User u, int workoutId) {
        u.getWorkouts().remove(u.findWorkout(workoutId));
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

    public Exercise addExercise(User u, int workoutId, Exercise e) {
        u.findWorkout(workoutId).addExercise(e);
        save();
        return e;
    }

    /** Edit = build a new exercise from the form and put it where the old one was. */
    public Exercise updateExercise(User u, int workoutId, int exerciseId, Exercise updated) {
        u.findWorkout(workoutId).replaceExercise(exerciseId, updated);
        save();
        return updated;
    }

    public void removeExercise(User u, int workoutId, int exerciseId) {
        u.findWorkout(workoutId).removeExercise(exerciseId);
        save();
    }
}
