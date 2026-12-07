package com.fitplan.model;

/**
 * The person using FitPlan. Their body weight is used for every calorie
 * calculation; height gives the BMI; the goal gives a training tip.
 *
 * IMMUTABLE class: all fields are final and there are no setters.
 * Changing the profile means creating a new Profile object.
 * Age 0, height 0 and gender "" mean "not filled in".
 */
public class Profile {

    public static final String[] GENDERS = {"male", "female", "other"};
    public static final int MAX_NAME_LENGTH = 40;

    private final String name;
    private final int age;
    private final String gender;
    private final double heightCm;
    private final double weightKg;
    private final Goal goal;

    public Profile(String name, int age, String gender, double heightCm, double weightKg, Goal goal) {
        name = name == null ? "" : name.trim();
        gender = gender == null ? "" : gender;
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name is too long (max " + MAX_NAME_LENGTH + " characters)");
        }
        if (age != 0 && (age < 10 || age > 100)) {
            throw new IllegalArgumentException("Age must be between 10 and 100");
        }
        if (!gender.isEmpty() && !isValidGender(gender)) {
            throw new IllegalArgumentException("Gender must be male, female or other");
        }
        if (heightCm != 0 && (heightCm < 100 || heightCm > 250)) {
            throw new IllegalArgumentException("Height must be between 100 and 250 cm");
        }
        Workout.checkBodyWeight(weightKg);
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.goal = goal == null ? Goal.GENERAL_FITNESS : goal;
    }

    // OVERLOADED constructor: only a weight known (first run, or an old save file)
    public Profile(double weightKg) {
        this("", 0, "", 0, weightKg, Goal.GENERAL_FITNESS);
    }

    private static boolean isValidGender(String g) {
        for (String s : GENDERS) {
            if (s.equals(g)) return true;
        }
        return false;
    }

    public boolean hasHeight() { return heightCm > 0; }

    /** Body Mass Index = weight (kg) / height (m) squared. */
    public double getBmi() {
        if (!hasHeight()) return 0;
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    public String getBmiCategory() {
        double bmi = getBmi();
        if (bmi == 0) return "";
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Overweight";
        return "Obese";
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public double getHeightCm() { return heightCm; }
    public double getWeightKg() { return weightKg; }
    public Goal getGoal() { return goal; }

    @Override
    public String toString() {
        String who = name.isEmpty() ? "Profile" : name;
        String bmi = hasHeight() ? String.format(", BMI %.1f (%s)", getBmi(), getBmiCategory()) : "";
        return who + ": " + weightKg + " kg" + bmi + ", goal " + goal.getLabel();
    }
}
