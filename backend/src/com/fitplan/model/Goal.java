package com.fitplan.model;

/**
 * ENUM: a fixed list of training goals. Each constant is an object with its own
 * fields (a label and a training tip), set through the enum's constructor.
 */
public enum Goal {
    HYPERTROPHY("Hypertrophy", "8-12 reps at a moderate weight, 3-4 sets, 60-90 s rest."),
    STRENGTH("Strength training", "Heavy weight for 3-6 reps, 2-3 min rest between sets."),
    FAT_LOSS("Fat loss", "Mix cardio or HIIT with strength work to keep the calorie total high."),
    MUSCLE_GAIN("Muscle gain", "Add a little weight or a rep each week, and eat in a small surplus."),
    GENERAL_FITNESS("General fitness", "A bit of everything: cardio, strength and mobility.");

    private final String label;
    private final String tip;

    // Enum constructors are always private: the constants above are the only objects
    Goal(String label, String tip) {
        this.label = label;
        this.tip = tip;
    }

    public String getLabel() { return label; }
    public String getTip() { return tip; }

    /** "FAT_LOSS" -> Goal.FAT_LOSS. Nothing chosen -> GENERAL_FITNESS. */
    public static Goal fromName(String name) {
        if (name == null || name.isEmpty()) {
            return GENERAL_FITNESS;
        }
        try {
            return Goal.valueOf(name);   // built-in enum method
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown goal: " + name);
        }
    }
}
