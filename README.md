# FitPlan - Gym Workout Planner

> Mini project for **Object Oriented Programming with Java** (Semester 3)

| Name | USN |
|---|---|
| Krishna Das Nanda Kumar | 1RF25CS070 |
| Krish Rathore | 1RF25CS069 |

![FitPlan screenshot](docs/screenshot.png)

A full-stack web app where you create gym workouts, add exercises (Cardio, HIIT, Strength, Yoga),
and instantly see **total calories burned** and **total duration**, with a bar showing how the
calories split across exercise types. Any exercise can be edited after it is added, and every
workout is saved to a text file, so nothing is lost when the server restarts.

A **profile** holds your name, age, gender, height, weight and goal (hypertrophy, strength training,
fat loss, muscle gain or general fitness). It shows your BMI and a training tip for the goal, and
every workout's calories are worked out with the profile's body weight.

The page has three panels: your profile and workouts on the left, the selected workout in the
middle (its cover is drawn from how its calories split across exercise types), and the
add / edit / profile forms on the right.

- **Backend:** pure Java, using Java's built-in `com.sun.net.httpserver` (no libraries, no database:
  workouts are saved to `backend/data/workouts.txt`)
- **Frontend:** HTML + CSS + JavaScript, talks to the Java backend through a small REST API

## How to run
Requires JDK 8 or newer (`java -version` in a terminal should work).

- **Windows:** double-click `run.bat`
- **Mac/Linux:** run `./run.sh`

Then open **http://localhost:8080** in your browser. The console also prints a sample workout.

Manual way:
```
cd backend
javac -d out src/com/fitplan/*.java src/com/fitplan/*/*.java
java -cp out com.fitplan.Main
```

### Deployment
The app is deployed on [Render](https://render.com) using the included `Dockerfile`.
Every push to the `main` branch automatically redeploys the live site.
The server reads the `PORT` environment variable that Render provides.
On Render's free plan the disk is reset on every redeploy, so saved workouts last until the next deploy.

---

## Project structure (5 packages)
```
backend/src/com/fitplan/
├── Main.java                    entry point: sample data + starts server
├── interfaces/                  PACKAGE com.fitplan.interfaces
│   ├── Timed.java               exercises measured by time
│   └── RepBased.java            exercises measured by sets x reps
├── model/                       PACKAGE com.fitplan.model
│   ├── Exercise.java            ABSTRACT superclass
│   ├── Cardio.java              extends Exercise implements Timed
│   ├── HIIT.java                extends Cardio  (multilevel inheritance)
│   ├── Strength.java            extends Exercise implements RepBased
│   ├── Yoga.java                extends Exercise implements Timed
│   ├── Workout.java             holds a list of Exercises, computes totals
│   ├── Profile.java             the user: weight, height, age, gender, goal, BMI
│   └── Goal.java                ENUM of training goals, each with a label and a tip
├── service/WorkoutService.java  PACKAGE com.fitplan.service - business logic
├── storage/WorkoutStore.java    PACKAGE com.fitplan.storage - saves/loads workouts (text file)
└── server/ApiServer.java        PACKAGE com.fitplan.server - web server / REST API
frontend/
├── index.html                   page layout + forms
├── style.css                    styling
└── app.js                       calls the Java API, draws the page
```

## Class diagram
```
     <<interface>> Timed            <<interface>> RepBased
       /            \                        |
      /     Exercise (abstract)              |
     /     /        |         \              |
  Cardio ----+    Yoga ------+ Strength -----+
    |
   HIIT                    Workout  --has many-->  Exercise
```
- `Cardio` and `Yoga` are **Timed** (measured in minutes).
- `Strength` is **RepBased** (sets x reps). Its duration is *calculated* from reps + rest time.
- `HIIT` inherits from `Cardio`, so it is Timed too (inherited interface).

---

## OOP concepts: where to find each one

### Module 1 - Overview of Java
| Concept | Where |
|---|---|
| `main` method, classes | `Main.java` |
| Data types, operators | calorie formulas in `Cardio`, `Strength`, `Yoga` |
| Arrays | `Exercise[] sample` in `Main.java` |
| Loops (`for`, for-each) | `Workout.getTotalCalories()`, `Workout.removeExercise()` |
| `if/else`, `switch`, ternary `?:` | `Exercise.intensityFactor()`, `Yoga.getMet()`, `WorkoutService.createExercise()`, `Strength.getDetails()` |

### Module 2 - Classes and Methods
| Concept | Where |
|---|---|
| Class & object | every model class; `new Cardio(...)` in `Main` |
| Constructors | every model class |
| Constructor overloading + `this(...)` | `Exercise(name)` calls `Exercise(name, intensity)`; `Strength(name, sets, reps)`; `Workout(name)`; `Profile(weightKg)` |
| `this` keyword | `this.name = name` in constructors |
| Method overloading | `Exercise.caloriesBurned()` vs `caloriesBurned(double bodyWeightKg)` |
| Encapsulation | `private` fields + getters; validation in `setIntensity()`, `Workout` and `Profile` constructors |
| Immutable class | `Profile`: all fields `final`, no setters; saving a profile makes a new object |
| Access modifiers | `public`, `private`, `protected` (`name`, `metFormula()`) |
| `static` variables & methods | `Exercise.nextId`, `totalCreated`, `getTotalCreated()`, `DEFAULT_BODY_WEIGHT` |
| `final` variables | `private final int id`, constants like `SECONDS_PER_REP` |
| Returning objects / passing objects | `WorkoutService.createExercise()` returns an `Exercise`; `Workout.addExercise(Exercise e)` |

### Module 3 - Inheritance
| Concept | Where |
|---|---|
| Single inheritance (`extends`) | `Cardio`, `Strength`, `Yoga` extend `Exercise` |
| Multilevel inheritance | `Exercise -> Cardio -> HIIT` |
| `super(...)` constructor call | first line of every subclass constructor |
| `super.method()` | `HIIT.caloriesBurned()` calls `super.caloriesBurned()`; `HIIT.getDetails()` |
| Method overriding (`@Override`) | `caloriesBurned()`, `getDurationMinutes()`, `getType()`, `getDetails()`, `toString()` |
| Abstract class & abstract methods | `Exercise` (`caloriesBurned`, `getDurationMinutes`, `getType`, `getDetails`) |
| `final` method (cannot override) | `Exercise.getId()` |
| Runtime polymorphism / dynamic method dispatch | `Workout.getTotalCalories()` calls `e.caloriesBurned()` on each `Exercise` and the subclass version runs |
| Upcasting (superclass reference -> subclass object) | `Exercise[] sample = { new Cardio(...), ... }`; return type of `createExercise()` |
| `Object` class / `toString()` | `Exercise.toString()` overrides `Object.toString()` |

### Module 3 - Packages and Interfaces
| Concept | Where |
|---|---|
| Packages | `com.fitplan.model`, `.interfaces`, `.service`, `.storage`, `.server` |
| `import` | top of every file, e.g. `import com.fitplan.interfaces.Timed;` |
| Defining an interface | `Timed`, `RepBased` |
| Implementing an interface | `Cardio implements Timed`, `Strength implements RepBased` |
| `extends` + `implements` together | `class Cardio extends Exercise implements Timed` |
| Interface constant | `Timed.MAX_MINUTES` |
| Default method | `Timed.formatDuration()`, `RepBased.getTotalReps()` |
| Static interface method | `Timed.isValidMinutes()` (used in `Cardio`/`Yoga` constructors) |
| `instanceof` with an interface | `Workout.getTimedCount()` |
| Exception handling | constructors throw `IllegalArgumentException`; `ApiServer.handle()` catches it and sends the error to the browser |
| Downcasting after `instanceof` | `WorkoutStore.toLine()`: `(HIIT) e`, `(Strength) e` to reach subclass getters |

### Extra - File handling and more
| Concept | Where |
|---|---|
| Writing a file (`PrintWriter`) | `WorkoutStore.save()` |
| Reading a file (`BufferedReader`) | `WorkoutStore.loadInto()` |
| try-with-resources | both of the above: the file is closed automatically |
| Checked exceptions (`throws IOException`) | `WorkoutStore.save()`, caught in `WorkoutService.save()` |
| Catching an exception and carrying on | `loadInto()` skips a broken line instead of failing the whole load |
| Varargs (`Object... parts`) | `WorkoutStore.join()` |
| `enum` with fields and a constructor | `Goal` (`HYPERTROPHY("Hypertrophy", tip)`), `Goal.valueOf()` in `Goal.fromName()` |
| Static array + loop | `Yoga.STYLES`, `Yoga.isValidStyle()` |

---

## How the calories are calculated (method overriding)
Standard fitness formula: **calories = MET x body weight (kg) x time (hours)**, from `Exercise.metFormula()`.
Each subclass overrides `caloriesBurned()` with its own MET value:

| Class | Formula |
|---|---|
| Cardio | MET 8 x intensity factor (low 0.8 / medium 1.0 / high 1.25) |
| HIIT | Cardio's result (via `super`) x 1.15 afterburn bonus |
| Strength | MET 5 x intensity factor + (total reps x kg lifted x 0.002) |
| Yoga | MET by style: Hatha 2.5, Vinyasa 3.0, Power 4.0 |

Strength duration = (total reps x 4 sec + 60 sec rest per set), converted to minutes.

Input limits (checked in the constructors, shown as a message in the browser):
minutes 1-180, HIIT rounds 1-50, sets 1-20, reps 1-100, weight lifted 0-500 kg,
body weight 20-300 kg, height 100-250 cm, age 10-100, names up to 60 characters, Yoga style Hatha / Vinyasa / Power.

---

## How the full stack works (explain this flow)
1. User fills the **add exercise** form in the right panel (`index.html`).
2. `app.js` sends it to the backend: `POST /api/exercises` with form data.
3. `ApiServer` reads the form and calls `WorkoutService.createExercise(...)`.
4. The factory `switch` creates the right subclass (e.g. `new Yoga(...)`), stored as an `Exercise`.
5. It is added to the `Workout`'s `ArrayList<Exercise>`.
6. `app.js` calls `GET /api/workouts`. `ApiServer` calls `getTotalCalories()` / `getTotalMinutes()`
   (polymorphism) and sends back JSON.
7. `app.js` redraws the cards and table.

### REST API
| Method | URL | What it does |
|---|---|---|
| GET | `/api/workouts` | list all workouts with exercises and totals |
| POST | `/api/workouts` | create workout (`name`); it uses the profile's weight |
| GET | `/api/profile` | the profile, with BMI and the goal's tip |
| POST | `/api/profile` | save the profile (`name`, `age`, `gender`, `height`, `weight`, `goal`) |
| POST | `/api/workouts/delete` | delete workout (`id`) |
| POST | `/api/exercises` | add exercise (`workoutId`, `type`, `name`, + type-specific fields) |
| POST | `/api/exercises/update` | edit exercise (`workoutId`, `exerciseId`, + the same fields as adding) |
| POST | `/api/exercises/delete` | remove exercise (`workoutId`, `exerciseId`) |

---

## File-by-file explanation (for the presentation)
- **Exercise.java**: the blueprint every exercise follows. Abstract, so you can't create a plain
  "Exercise". It forces subclasses to say how they burn calories and how long they take.
  It holds shared things: id (auto-numbered with a static counter), name, intensity, the MET formula.
- **Cardio / Yoga**: time-based exercises, so they implement `Timed` and provide `getMinutes()`.
  They get `formatDuration()` free from the interface's default method.
- **HIIT**: a special Cardio. Reuses Cardio's calorie formula with `super` and adds 15%.
- **Strength**: rep-based, implements `RepBased`. It has 2 constructors: weighted and bodyweight.
- **Profile / Goal**: who is training. `Profile` checks every value in its constructor and works
  out the BMI; `Goal` is an enum, so the goal can only be one of the five fixed values.
  Changing the profile weight updates the weight of every workout.
- **Workout**: a list of exercises. The totals loop over the list without knowing which
  subclass each item is. That is polymorphism.
- **WorkoutService**: stores workouts, creates the correct exercise subclass (factory method),
  and saves to the file after every change. Editing builds a new exercise and puts it in the old one's place.
- **WorkoutStore**: turns each workout and exercise into one line of text and back.
  It uses `instanceof` to find each exercise's real class, so it knows which fields to write.
- **ApiServer**: the bridge between browser and Java. Each URL is mapped to a service method,
  and results are converted to JSON text.
- **Main**: loads the saved workouts (or creates a sample one on the first run), prints them
  (console demo of overriding), starts the server.
- **app.js**: sends form data with `fetch`, receives JSON, and draws the three panels: the workout
  list, the selected workout (cover, calorie bar, exercise list) and the forms on the right.
  The edit button fills the exercise form with that exercise's values and switches it into edit mode.
