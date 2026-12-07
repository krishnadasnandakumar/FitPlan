package com.fitplan.storage;

import com.fitplan.model.*;
import com.fitplan.service.WorkoutService;

import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.List;

/**
 * Saves workouts to a plain text file and loads them back, so nothing is lost
 * when the server restarts.
 *
 * Shows: FILE I/O (BufferedReader / PrintWriter), try-with-resources,
 * checked exceptions (IOException), instanceof + downcasting.
 *
 * File format, one record per line (text is URL-encoded so "|" can't break it):
 *   account|3f9c0a...|0   (cookie id: 32 hex characters, then which profile is active)
 *   profile|Krish|19|male|178.0|72.0|HYPERTROPHY     (starts a new profile in the account)
 *   workout|Full+Body+Monday|72.0
 *   cardio|Treadmill+Run|medium|20
 *   hiit|Burpee+Circuit|12|6
 *   strength|Bench+Press|high|4|10|50.0
 *   yoga|Cool-down+Stretch|Hatha|15|Slow+breathing      (an optional last field: the description)
 * Profile lines belong to the account line above them, workout lines to the
 * profile line above them, and exercise lines to the workout line above them.
 */
public class WorkoutStore {

    private static final String SEP = "|";

    /** How many fields each exercise line has before the optional description. */
    private static final java.util.Map<String, Integer> FIELDS = new java.util.HashMap<String, Integer>();
    static {
        FIELDS.put("cardio", 4);
        FIELDS.put("hiit", 4);
        FIELDS.put("strength", 6);
        FIELDS.put("yoga", 4);
    }
    private final File file;

    public WorkoutStore(File file) {
        this.file = file;
    }

    public File getFile() { return file; }

    // ===================== SAVE =====================

    public void save(Collection<Account> accounts) throws IOException {
        File dir = file.getAbsoluteFile().getParentFile();
        if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Cannot create folder " + dir);
        }
        // Write to a temporary file first, then swap it in, so a crash
        // half-way through never leaves a broken save file behind.
        File tmp = new File(file.getPath() + ".tmp");
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8"))) {
            out.println("# FitPlan saved workouts");
            for (Account a : accounts) {
                List<User> users = a.getUsers();
                out.println(join("account", a.getId(), users.indexOf(a.getActiveUser())));
                for (User u : users) {
                    Profile p = u.getProfile();
                    out.println(join("profile", enc(p.getName()), p.getAge(), p.getGender(),
                            p.getHeightCm(), p.getWeightKg(), p.getGoal().name()));
                    for (Workout w : u.getWorkouts()) {
                        out.println(join("workout", enc(w.getName()), String.valueOf(w.getBodyWeightKg())));
                        for (Exercise e : w.getExercises()) {
                            out.println(toLine(e));
                        }
                    }
                }
            }
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Turns one exercise into a line of text. instanceof finds the real class,
     * then a DOWNCAST gives access to that subclass's own getters.
     * HIIT is checked before Cardio because a HIIT object IS also a Cardio.
     */
    private String toLine(Exercise e) {
        String line = typeLine(e);
        return e.getDescription().isEmpty() ? line : line + SEP + enc(e.getDescription());
    }

    private String typeLine(Exercise e) {
        String name = enc(e.getName());
        if (e instanceof HIIT) {
            HIIT h = (HIIT) e;
            return join("hiit", name, h.getMinutes(), h.getRounds());
        } else if (e instanceof Cardio) {
            Cardio c = (Cardio) e;
            return join("cardio", name, c.getIntensity(), c.getMinutes());
        } else if (e instanceof Strength) {
            Strength s = (Strength) e;
            return join("strength", name, s.getIntensity(), s.getSets(), s.getReps(), s.getWeightLifted());
        } else if (e instanceof Yoga) {
            Yoga y = (Yoga) e;
            return join("yoga", name, y.getStyle(), y.getMinutes());
        }
        throw new IllegalArgumentException("Cannot save exercise type " + e.getType());
    }

    // ===================== LOAD =====================

    /**
     * Reads the file and rebuilds every account, profile and workout through the service.
     * A broken line is skipped with a warning instead of stopping the whole load.
     * @return how many accounts were loaded (0 if there is no file yet)
     */
    public int loadInto(WorkoutService service) throws IOException {
        if (!file.isFile()) {
            return 0;
        }
        int count = 0;
        Account account = null;
        int activeIndex = 0;    // which profile of the account is active
        int profileIndex = 0;   // how many profiles of the account were read so far
        User user = null;
        Workout current = null;
        int lineNo = 0;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) {
                lineNo++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|");
                try {
                    if (p[0].equals("account")) {
                        account = null; user = null; current = null;
                        if (!WorkoutService.isValidAccountId(p[1])) {
                            throw new IllegalArgumentException("bad account id");
                        }
                        account = service.addAccount(p[1]);
                        activeIndex = p.length > 2 ? Integer.parseInt(p[2]) : 0;
                        profileIndex = 0;
                        count++;
                    } else if (account == null) {
                        throw new IllegalArgumentException("line before any account (older save file?)");
                    } else if (p[0].equals("profile")) {
                        user = null; current = null;   // a broken profile line must not adopt the next workouts
                        user = account.addUser(new User(new Profile(dec(p[1]), Integer.parseInt(p[2]), p[3],
                                Double.parseDouble(p[4]), Double.parseDouble(p[5]), Goal.fromName(p[6]))));
                        if (profileIndex == activeIndex) {
                            account.switchTo(user.getId());
                        }
                        profileIndex++;
                    } else if (user == null) {
                        throw new IllegalArgumentException("workout before any profile");
                    } else if (p[0].equals("workout")) {
                        current = service.createWorkout(user, dec(p[1]), Double.parseDouble(p[2]));
                    } else if (current == null) {
                        throw new IllegalArgumentException("exercise before any workout");
                    } else {
                        Exercise ex = parseExercise(service, p);
                        int fields = FIELDS.get(p[0]);
                        if (p.length > fields) {
                            ex.setDescription(dec(p[fields]));   // optional description after the fixed fields
                        }
                        current.addExercise(ex);
                    }
                } catch (RuntimeException ex) {   // bad number, missing field, invalid value...
                    System.out.println("Skipping line " + lineNo + " of " + file + ": " + ex.getMessage());
                }
            }
        }
        return count;
    }

    private Exercise parseExercise(WorkoutService s, String[] p) throws UnsupportedEncodingException {
        String type = p[0];
        String name = dec(p[1]);
        switch (type) {
            case "cardio":
                return s.createExercise(type, name, p[2], Integer.parseInt(p[3]), 0, 0, 0, null, 0);
            case "hiit":
                return s.createExercise(type, name, "high", Integer.parseInt(p[2]), 0, 0, 0, null, Integer.parseInt(p[3]));
            case "strength":
                return s.createExercise(type, name, p[2], 0, Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                        Double.parseDouble(p[5]), null, 0);
            case "yoga":
                return s.createExercise(type, name, null, Integer.parseInt(p[3]), 0, 0, 0, p[2], 0);
            default:
                throw new IllegalArgumentException("unknown record type " + type);
        }
    }

    // ===================== helpers =====================

    /** VARARGS: join("cardio", name, "medium", 20) -> "cardio|name|medium|20" */
    private static String join(Object... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(SEP);
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    private static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (UnsupportedEncodingException e) { throw new RuntimeException(e); }
    }

    private static String dec(String s) throws UnsupportedEncodingException {
        return URLDecoder.decode(s, "UTF-8");
    }
}
