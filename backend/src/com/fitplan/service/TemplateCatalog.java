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
        CUES.put("Lateral Raises",
                "Slight bend in the elbows. Raise to shoulder height leading with the elbows, lower slowly.");
        CUES.put("Tricep Pushdowns",
                "Elbows pinned to your sides. Push down until the arms are straight, control the way up.");
        CUES.put("Deadlift",
                "Bar over mid-foot, flat back. Push the floor away and stand tall; keep the bar close to the legs.");
        CUES.put("Pull-ups",
                "Start from a dead hang. Pull your chest to the bar, lower all the way down each rep.");
        CUES.put("Barbell Row",
                "Hinge to about 45 degrees with a flat back. Pull the bar to the lower ribs, squeeze the shoulder blades.");
        CUES.put("Face Pulls",
                "Rope at face height. Pull towards the eyes with elbows high, rotate the hands back at the end.");
        CUES.put("Bicep Curls",
                "Elbows still at your sides. Curl up without swinging, lower slowly.");
        CUES.put("Back Squat",
                "Bar on upper back, brace hard. Sit down between the hips until thighs are parallel, drive up.");
        CUES.put("Romanian Deadlift",
                "Soft knees. Push the hips back and slide the bar down the thighs until you feel the hamstrings, then stand.");
        CUES.put("Leg Press",
                "Feet shoulder-width on the platform. Lower until knees reach about 90 degrees; don't lock out hard.");
        CUES.put("Walking Lunges",
                "Long step, back knee nearly touching the floor, torso upright. Push through the front heel.");
        CUES.put("Calf Raises",
                "Full stretch at the bottom, pause at the top. Slow and controlled.");
        CUES.put("Dips",
                "Lean slightly forward, lower until the upper arms are parallel to the floor, press back up.");
        CUES.put("Bulgarian Split Squat",
                "Rear foot on a bench. Drop straight down on the front leg, keep the front knee over the foot.");
        CUES.put("Hanging Leg Raises",
                "Hang from the bar, raise the legs without swinging, lower under control.");
        CUES.put("Seated Cable Row",
                "Sit tall. Pull the handle to your stomach, squeeze the shoulder blades, let the arms stretch forward.");
        CUES.put("Barbell Curls",
                "Shoulder-width grip, elbows by your sides. Curl without leaning back.");
        CUES.put("Skull Crushers",
                "Lying on a bench, lower the bar to the forehead by bending only the elbows, then extend.");
        CUES.put("Leg Curls",
                "Hips pressed into the pad. Curl the heels towards the glutes, lower slowly.");
        CUES.put("Bike Intervals",
                "Rounds of 30 s all-out, then 60 s easy pedalling.");
        CUES.put("Kettlebell Swings",
                "Hinge, not squat. Snap the hips forward to float the bell to chest height, arms relaxed.");
        CUES.put("Goblet Squat",
                "Hold the weight at your chest, elbows inside the knees. Squat deep with an upright torso.");
        CUES.put("Rowing Machine",
                "Legs, then body, then arms on the way back; reverse on the way forward. Steady strong pace.");
        CUES.put("Incline Walk",
                "Treadmill at 8-12% incline, brisk pace. Don't hold the rails.");
        CUES.put("Burpee Circuit",
                "Squat, kick back to a plank, chest down, jump back in and up. Rest briefly between rounds.");
        CUES.put("Vinyasa Flow",
                "Flowing sequence of poses linked with the breath.");
        CUES.put("Treadmill Warm-up",
                "Easy jog or brisk walk to raise the heart rate before lifting.");
        CUES.put("Treadmill Run",
                "Comfortable pace where you could still speak in short sentences.");
        CUES.put("Push-ups",
                "Body in a straight line. Chest to just above the floor, elbows about 45 degrees from the body.");
        CUES.put("Dumbbell Row",
                "One hand and knee on a bench. Pull the dumbbell to the hip, keep the back flat.");
        CUES.put("Mobility Flow",
                "Slow stretches for hips, shoulders and spine. Breathe deeply.");
        CUES.put("Cool-down Stretch",
                "Gentle stretches for the muscles you trained; hold each for 20-30 s.");
    }

    static {
        SplitTemplate ppl = new SplitTemplate("ppl", "Push Pull Legs", "PPL",
                "Three days, each training one movement pattern. The classic split for building muscle.",
                Goal.HYPERTROPHY);
        ppl.day("Push Day")
                .add(() -> cue(new Strength("Bench Press", "high", 4, 8, 40)))
                .add(() -> cue(new Strength("Overhead Press", "medium", 3, 10, 25)))
                .add(() -> cue(new Strength("Incline Dumbbell Press", "medium", 3, 12, 16)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 3, 15, 6)))
                .add(() -> cue(new Strength("Tricep Pushdowns", "medium", 3, 12, 20)));
        ppl.day("Pull Day")
                .add(() -> cue(new Strength("Deadlift", "high", 3, 5, 60)))
                .add(() -> cue(new Strength("Pull-ups", 4, 8)))
                .add(() -> cue(new Strength("Barbell Row", "medium", 4, 10, 40)))
                .add(() -> cue(new Strength("Face Pulls", "low", 3, 15, 15)))
                .add(() -> cue(new Strength("Bicep Curls", "medium", 3, 12, 10)));
        ppl.day("Leg Day")
                .add(() -> cue(new Strength("Back Squat", "high", 4, 8, 50)))
                .add(() -> cue(new Strength("Romanian Deadlift", "medium", 3, 10, 40)))
                .add(() -> cue(new Strength("Leg Press", "medium", 3, 12, 80)))
                .add(() -> cue(new Strength("Walking Lunges", "medium", 3, 12, 10)))
                .add(() -> cue(new Strength("Calf Raises", "low", 4, 15, 30)));
        ALL.add(ppl);

        SplitTemplate ul = new SplitTemplate("upper-lower", "Upper / Lower", "U/L",
                "Two days of heavy compound lifts with low reps. Run it twice a week for strength.",
                Goal.STRENGTH);
        ul.day("Upper Body")
                .add(() -> cue(new Strength("Bench Press", "high", 5, 5, 50)))
                .add(() -> cue(new Strength("Barbell Row", "high", 5, 5, 45)))
                .add(() -> cue(new Strength("Overhead Press", "high", 3, 6, 30)))
                .add(() -> cue(new Strength("Pull-ups", 3, 6)))
                .add(() -> cue(new Strength("Dips", 3, 10)));
        ul.day("Lower Body")
                .add(() -> cue(new Strength("Back Squat", "high", 5, 5, 60)))
                .add(() -> cue(new Strength("Deadlift", "high", 3, 5, 70)))
                .add(() -> cue(new Strength("Bulgarian Split Squat", "medium", 3, 8, 12)))
                .add(() -> cue(new Strength("Hanging Leg Raises", 3, 12)));
        ALL.add(ul);

        SplitTemplate arnold = new SplitTemplate("arnold", "Arnold Split", "ARN",
                "Chest and back together, then shoulders and arms, then legs. High volume for size.",
                Goal.MUSCLE_GAIN);
        arnold.day("Chest & Back")
                .add(() -> cue(new Strength("Bench Press", "high", 4, 10, 40)))
                .add(() -> cue(new Strength("Incline Dumbbell Press", "medium", 3, 12, 16)))
                .add(() -> cue(new Strength("Pull-ups", 4, 8)))
                .add(() -> cue(new Strength("Seated Cable Row", "medium", 3, 12, 35)));
        arnold.day("Shoulders & Arms")
                .add(() -> cue(new Strength("Overhead Press", "high", 4, 8, 25)))
                .add(() -> cue(new Strength("Lateral Raises", "low", 3, 15, 6)))
                .add(() -> cue(new Strength("Barbell Curls", "medium", 3, 10, 20)))
                .add(() -> cue(new Strength("Skull Crushers", "medium", 3, 10, 15)));
        arnold.day("Legs")
                .add(() -> cue(new Strength("Back Squat", "high", 4, 10, 45)))
                .add(() -> cue(new Strength("Leg Curls", "medium", 3, 12, 30)))
                .add(() -> cue(new Strength("Leg Press", "medium", 3, 12, 80)))
                .add(() -> cue(new Strength("Calf Raises", "low", 4, 15, 30)));
        ALL.add(arnold);

        SplitTemplate fat = new SplitTemplate("conditioning", "Fat-loss Conditioning", "BURN",
                "Intervals, full-body circuits and steady cardio to keep the calories burned high.",
                Goal.FAT_LOSS);
        fat.day("HIIT & Strength")
                .add(() -> cue(new HIIT("Bike Intervals", 15, 8)))
                .add(() -> cue(new Strength("Kettlebell Swings", "high", 4, 15, 16)))
                .add(() -> cue(new Strength("Goblet Squat", "medium", 3, 15, 12)))
                .add(() -> cue(new Cardio("Rowing Machine", "high", 15)));
        fat.day("Cardio & Mobility")
                .add(() -> cue(new Cardio("Incline Walk", "medium", 30)))
                .add(() -> cue(new HIIT("Burpee Circuit", 10, 5)))
                .add(() -> cue(new Yoga("Vinyasa Flow", "Vinyasa", 20)));
        ALL.add(fat);

        SplitTemplate full = new SplitTemplate("full-body", "Full Body", "FB",
                "One balanced session for the whole body. Do it two or three times a week.",
                Goal.GENERAL_FITNESS);
        full.day("Full Body")
                .add(() -> cue(new Cardio("Treadmill Warm-up", "low", 10)))
                .add(() -> cue(new Strength("Goblet Squat", "medium", 3, 12, 16)))
                .add(() -> cue(new Strength("Push-ups", 3, 15)))
                .add(() -> cue(new Strength("Dumbbell Row", "medium", 3, 12, 14)))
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
