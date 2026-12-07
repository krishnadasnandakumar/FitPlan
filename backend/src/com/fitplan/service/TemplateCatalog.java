package com.fitplan.service;

import com.fitplan.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The premade splits users can add with one click.
 * The list is filled once, in a STATIC INITIALIZER BLOCK, when the class is first used.
 * Weights are sensible starting points; every exercise can be edited after adding.
 */
public final class TemplateCatalog {

    private static final List<SplitTemplate> ALL = new ArrayList<SplitTemplate>();

    /** Short form cues by exercise name, given as the description of premade exercises. */
    private static final Map<String, String> CUES = new HashMap<String, String>();

    private TemplateCatalog() { }  // only static members: no objects of this class

    /** Gives an exercise its form cue (if there is one) and returns it, for use inside the lambdas. */
    public static Exercise cue(Exercise e) {
        String text = CUES.get(e.getName());
        if (text != null) {
            e.setDescription(text);
        }
        return e;
    }

    static {
        CUES.put("Bench Press",
                "Feet planted, shoulder blades pinched. Lower the bar to mid-chest, press up and slightly back.");
        CUES.put("Overhead Press",
                "Squeeze glutes and brace. Press from the collarbones to straight overhead, head through at the top.");
        CUES.put("Incline Dumbbell Press",
                "Bench at 30-45 degrees. Lower the dumbbells to upper chest, elbows about 45 degrees from the body.");
        CUES.put("Dumbbell Shoulder Press",
                "Seated, back against the pad. Lower the dumbbells to ear height, press up without arching the back.");
        CUES.put("Cable Flyes",
                "Slight bend in the elbows. Open the arms wide until the chest stretches, then hug the handles together.");
        CUES.put("Lateral Raises",
                "Slight bend in the elbows. Raise to shoulder height leading with the elbows, lower slowly.");
        CUES.put("Reverse Flyes",
                "Hinge forward with a flat back. Raise the dumbbells out to the sides, squeezing the backs of the shoulders.");
        CUES.put("Face Pulls",
                "Rope at face height. Pull towards the eyes with elbows high, rotate the hands back at the end.");
        CUES.put("Tricep Pushdowns",
                "Elbows pinned to your sides. Push down until the arms are straight, control the way up.");
        CUES.put("Overhead Triceps Extension",
                "Elbows pointing up, lower the weight behind the head for a deep stretch, then extend. Grew the triceps "
                        + "more than pushdowns in a 2023 study.");
        CUES.put("Dips",
                "Lean slightly forward, lower until the upper arms are parallel to the floor, press back up.");
        CUES.put("Push-ups",
                "Body in a straight line. Chest to just above the floor, elbows about 45 degrees from the body.");
        CUES.put("Pull-ups",
                "Start from a dead hang. Pull your chest to the bar, lower all the way down each rep.");
        CUES.put("Lat Pulldown",
                "Thighs under the pad. Pull the bar to the upper chest with the elbows driving down, let the arms "
                        + "stretch fully at the top.");
        CUES.put("Barbell Row",
                "Hinge to about 45 degrees with a flat back. Pull the bar to the lower ribs, squeeze the shoulder blades.");
        CUES.put("Seated Cable Row",
                "Sit tall. Pull the handle to your stomach, squeeze the shoulder blades, let the arms stretch forward.");
        CUES.put("Barbell Curls",
                "Shoulder-width grip, elbows by your sides. Curl without leaning back.");
        CUES.put("Bicep Curls",
                "Elbows still at your sides. Curl up without swinging, lower slowly.");
        CUES.put("Incline Dumbbell Curl",
                "Bench at 45-60 degrees, arms hanging behind the body for a stretch. Curl without moving the elbows forward.");
        CUES.put("Deadlift",
                "Bar over mid-foot, flat back. Push the floor away and stand tall; keep the bar close to the legs.");
        CUES.put("Back Squat",
                "Bar on upper back, brace hard. Sit down between the hips to at least parallel, drive up.");
        CUES.put("Goblet Squat",
                "Hold the weight at your chest, elbows inside the knees. Squat deep with an upright torso.");
        CUES.put("Romanian Deadlift",
                "Soft knees. Push the hips back and slide the bar down the thighs until you feel the hamstrings, then stand.");
        CUES.put("Dumbbell Romanian Deadlift",
                "Soft knees. Push the hips back, dumbbells close to the legs, until the hamstrings stretch; then stand.");
        CUES.put("Leg Press",
                "Feet shoulder-width on the platform. Lower until knees reach about 90 degrees; don't lock out hard.");
        CUES.put("Bulgarian Split Squat",
                "Rear foot on a bench. Drop straight down on the front leg, keep the front knee over the foot.");
        CUES.put("Walking Lunges",
                "Long step, back knee nearly touching the floor, torso upright. Push through the front heel.");
        CUES.put("Seated Leg Curl",
                "Thigh pad snug. Curl the heels under the seat, straighten fully between reps. Seated grew the "
                        + "hamstrings more than lying curls in a 2021 study.");
        CUES.put("Calf Raises",
                "Full stretch at the bottom, pause at the top. Slow and controlled.");
        CUES.put("Hanging Leg Raises",
                "Hang from the bar, raise the legs without swinging, lower under control.");
        CUES.put("Dead Bug",
                "On your back, lower back pressed to the floor. Extend the opposite arm and leg slowly, then switch.");
        CUES.put("Bike Intervals",
                "Rounds of 30 s all-out, then 60 s easy pedalling.");
        CUES.put("Incline Walk",
                "Treadmill at 8-12% incline, brisk pace. Don't hold the rails.");
        CUES.put("Treadmill Warm-up",
                "Easy jog or brisk walk to raise the heart rate before lifting.");
        CUES.put("Treadmill Run",
                "Comfortable pace where you could still speak in short sentences.");
        CUES.put("Burpee Circuit",
                "Squat, kick back to a plank, chest down, jump back in and up. Rest briefly between rounds.");
        CUES.put("Mobility Flow",
                "Slow stretches for hips, shoulders and spine. Breathe deeply.");
        CUES.put("Cool-down Stretch",
                "Gentle stretches for the muscles you trained; hold each for 20-30 s.");
    }

    /*
     * How the splits are built (sources in the README):
     *  - at least 10 hard sets per muscle per week for growth (Schoenfeld et al. 2017),
     *  - every muscle trained twice a week (Schoenfeld et al. 2016),
     *  - 6-15 reps near failure for size, heavy 4-6 rep sets for strength (Schoenfeld et al. 2017),
     *  - exercises that load muscles at long lengths: seated leg curls, overhead triceps extensions,
     *  - lifting while dieting to keep muscle (Murphy and Koehler 2022).
     */
    static {
        SplitTemplate ppl = new SplitTemplate("ppl", "Push Pull Legs", "PPL",
                "Push, Pull, Legs, then repeat: six days a week, so every muscle is trained twice and gets "
                        + "10-18 hard sets. Stop each set 1-2 reps short of failure.",
                Goal.HYPERTROPHY);
        ppl.day("Push Day")
                .add(() -> cue(new Strength("Bench Press", "high", 3, 8, 40)))
                .add(() -> cue(new Strength("Overhead Press", "medium", 3, 8, 25)))
                .add(() -> cue(new Strength("Incline Dumbbell Press", "medium", 3, 10, 16)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 4, 15, 6)))
                .add(() -> cue(new Strength("Overhead Triceps Extension", "low", 3, 12, 15)));
        ppl.day("Pull Day")
                .add(() -> cue(new Strength("Pull-ups", 3, 8)))
                .add(() -> cue(new Strength("Barbell Row", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Lat Pulldown", "medium", 3, 12, 40)))
                .add(() -> cue(new Strength("Face Pulls", "low", 4, 15, 15)))
                .add(() -> cue(new Strength("Incline Dumbbell Curl", "low", 3, 12, 8)));
        ppl.day("Leg Day")
                .add(() -> cue(new Strength("Back Squat", "high", 3, 8, 50)))
                .add(() -> cue(new Strength("Romanian Deadlift", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Bulgarian Split Squat", "medium", 3, 10, 10)))
                .add(() -> cue(new Strength("Seated Leg Curl", "low", 3, 12, 30)))
                .add(() -> cue(new Strength("Calf Raises", "low", 5, 15, 30)))
                .add(() -> cue(new Strength("Hanging Leg Raises", 3, 12)));
        ALL.add(ppl);

        SplitTemplate ul = new SplitTemplate("upper-lower", "Upper / Lower", "U/L",
                "Upper, Lower, rest, Upper, Lower: four days, every muscle twice a week. Heavy 4-6 rep sets on "
                        + "the big lifts build strength best; rest about 3 minutes between them.",
                Goal.STRENGTH);
        ul.day("Upper Body")
                .add(() -> cue(new Strength("Bench Press", "high", 4, 5, 50)))
                .add(() -> cue(new Strength("Barbell Row", "high", 4, 5, 45)))
                .add(() -> cue(new Strength("Overhead Press", "high", 3, 6, 30)))
                .add(() -> cue(new Strength("Pull-ups", 3, 6)))
                .add(() -> cue(new Strength("Dips", 2, 8)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 3, 12, 6)))
                .add(() -> cue(new Strength("Face Pulls", "low", 3, 15, 15)));
        ul.day("Lower Body")
                .add(() -> cue(new Strength("Back Squat", "high", 4, 5, 60)))
                .add(() -> cue(new Strength("Deadlift", "high", 3, 5, 70)))
                .add(() -> cue(new Strength("Leg Press", "medium", 2, 10, 80)))
                .add(() -> cue(new Strength("Seated Leg Curl", "medium", 3, 10, 30)))
                .add(() -> cue(new Strength("Calf Raises", "medium", 4, 10, 40)))
                .add(() -> cue(new Strength("Hanging Leg Raises", 3, 10)));
        ALL.add(ul);

        SplitTemplate arnold = new SplitTemplate("arnold", "Arnold Split", "ARN",
                "Chest & Back, Shoulders & Arms, Legs, then repeat: six days, every muscle twice a week with "
                        + "10-16 hard sets. Best after a few months of regular training.",
                Goal.MUSCLE_GAIN);
        arnold.day("Chest & Back")
                .add(() -> cue(new Strength("Bench Press", "high", 3, 8, 40)))
                .add(() -> cue(new Strength("Pull-ups", 3, 8)))
                .add(() -> cue(new Strength("Incline Dumbbell Press", "medium", 3, 10, 16)))
                .add(() -> cue(new Strength("Barbell Row", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Cable Flyes", "low", 2, 12, 10)))
                .add(() -> cue(new Strength("Lat Pulldown", "medium", 2, 12, 40)));
        arnold.day("Shoulders & Arms")
                .add(() -> cue(new Strength("Overhead Press", "high", 3, 8, 25)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 4, 15, 6)))
                .add(() -> cue(new Strength("Reverse Flyes", "low", 3, 15, 5)))
                .add(() -> cue(new Strength("Barbell Curls", "medium", 3, 10, 20)))
                .add(() -> cue(new Strength("Overhead Triceps Extension", "low", 3, 12, 15)));
        arnold.day("Legs")
                .add(() -> cue(new Strength("Back Squat", "high", 3, 8, 45)))
                .add(() -> cue(new Strength("Romanian Deadlift", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Walking Lunges", "medium", 3, 12, 10)))
                .add(() -> cue(new Strength("Seated Leg Curl", "low", 3, 12, 30)))
                .add(() -> cue(new Strength("Calf Raises", "low", 5, 15, 30)))
                .add(() -> cue(new Strength("Hanging Leg Raises", 3, 12)));
        ALL.add(arnold);

        SplitTemplate fat = new SplitTemplate("conditioning", "Fat-loss Strength & Cardio", "BURN",
                "Lift A and B on alternate days, three days a week, and do Conditioning on two other days. "
                        + "Lifting keeps your muscle while you diet; keep the calorie deficit moderate.",
                Goal.FAT_LOSS);
        fat.day("Full Body A")
                .add(() -> cue(new Strength("Back Squat", "high", 3, 8, 50)))
                .add(() -> cue(new Strength("Bench Press", "high", 3, 8, 40)))
                .add(() -> cue(new Strength("Lat Pulldown", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Romanian Deadlift", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 3, 15, 6)))
                .add(() -> cue(new Strength("Tricep Pushdowns", "low", 2, 12, 20)))
                .add(() -> cue(new Strength("Calf Raises", "low", 3, 15, 30)));
        fat.day("Full Body B")
                .add(() -> cue(new Strength("Bulgarian Split Squat", "medium", 3, 10, 10)))
                .add(() -> cue(new Strength("Overhead Press", "high", 3, 8, 25)))
                .add(() -> cue(new Strength("Seated Cable Row", "medium", 3, 10, 35)))
                .add(() -> cue(new Strength("Seated Leg Curl", "low", 3, 12, 30)))
                .add(() -> cue(new Strength("Incline Dumbbell Press", "medium", 3, 10, 16)))
                .add(() -> cue(new Strength("Bicep Curls", "low", 2, 12, 10)))
                .add(() -> cue(new Strength("Calf Raises", "low", 3, 15, 30)));
        fat.day("Conditioning")
                .add(() -> cue(new HIIT("Bike Intervals", 15, 8)))
                .add(() -> cue(new Cardio("Incline Walk", "medium", 30)))
                .add(() -> cue(new Yoga("Cool-down Stretch", "Hatha", 10)));
        ALL.add(fat);

        SplitTemplate full = new SplitTemplate("full-body", "Full Body", "FB",
                "Every major muscle group in one session, two or three times a week, as health guidelines "
                        + "recommend. A good start for beginners.",
                Goal.GENERAL_FITNESS);
        full.day("Full Body")
                .add(() -> cue(new Cardio("Treadmill Warm-up", "low", 5)))
                .add(() -> cue(new Strength("Goblet Squat", "medium", 3, 10, 16)))
                .add(() -> cue(new Strength("Dumbbell Romanian Deadlift", "medium", 3, 10, 14)))
                .add(() -> cue(new Strength("Push-ups", 3, 12)))
                .add(() -> cue(new Strength("Lat Pulldown", "medium", 3, 12, 35)))
                .add(() -> cue(new Strength("Dumbbell Shoulder Press", "medium", 2, 12, 10)))
                .add(() -> cue(new Strength("Dead Bug", 2, 10)))
                .add(() -> cue(new Yoga("Mobility Flow", "Hatha", 10)));
        ALL.add(full);
    }

    /** Read-only view, so nobody can change the catalogue from outside. */
    public static List<SplitTemplate> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    public static SplitTemplate find(String key) {
        for (SplitTemplate t : ALL) {
            if (t.getKey().equals(key)) {
                return t;
            }
        }
        throw new IllegalArgumentException("No premade split called " + key);
    }
}
