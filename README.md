# FitPlan

**A gym workout planner built in pure Java.** Plan workouts, log exercises and see the calories burned
and time spent, worked out for your own body weight.

[![Live demo](https://img.shields.io/badge/live%20demo-fitplan--krlr.onrender.com-ff6b35)](https://fitplan-krlr.onrender.com)
![Java 8+](https://img.shields.io/badge/Java-8%2B-1d1d1d)
![No dependencies](https://img.shields.io/badge/dependencies-none-1d1d1d)

> Mini project for **Object Oriented Programming with Java**, Semester 3

| Name | USN |
|---|---|
| Krishna Das Nanda Kumar | 1RF25CS070 |
| Krish Rathore | 1RF25CS069 |

![FitPlan screenshot](docs/screenshot.png)

---

## Contents
1. [Features](#features)
2. [Getting started](#getting-started)
3. [How it works](#how-it-works)
4. [Project structure](#project-structure)
5. [Class design](#class-design)
6. [OOP concepts: where to find each one](#oop-concepts-where-to-find-each-one)
7. [Premade splits: the evidence](#premade-splits-the-evidence)
8. [Calorie model](#calorie-model)
9. [REST API](#rest-api)
10. [Data storage](#data-storage)
11. [Deployment](#deployment)
12. [Known limitations](#known-limitations)
13. [File-by-file guide](#file-by-file-guide)

---

## Features

- **Workouts and exercises.** Create workouts and fill them with four kinds of exercise: Cardio,
  HIIT, Strength and Yoga. Every exercise can be edited or removed later, and can carry a short
  description (form cues or your own notes).
- **Premade splits.** Push Pull Legs, Upper / Lower, Arnold Split, Fat-loss Strength & Cardio and Full
  Body, built from training research (weekly sets, frequency and rep ranges per muscle; see
  [the evidence](#premade-splits-the-evidence)), with starting weights and form cues for every
  exercise. Preview a split with its time and
  calories for your weight, then add all its days as workouts in one click. The split that fits
  your profile's goal is marked.
- **Live totals.** Each workout shows its total calories and minutes, plus a bar showing how the
  calories split across exercise types.
- **Profiles.** Name, age, gender, height, weight and a training goal (hypertrophy, strength
  training, fat loss, muscle gain or general fitness). A profile shows its BMI and a tip for its
  goal, and every calorie figure uses that profile's body weight.
- **Several profiles, each with its own workouts.** Up to 10 profiles per browser, so friends or
  family can share one device. Switch with one click; the active profile is remembered.
- **No login.** Each browser gets its own account on the server through a cookie, so different
  browsers and devices never see each other's data.
- **Saved between restarts.** All data is written to a plain text file after every change and
  loaded again at startup.
- **Input validation.** Every value is checked in the Java constructors, and the browser shows a
  clear message instead of an error page.
- **Built for desktop and phone.** Three panels on desktop (library, workout, editor). On a phone:
  a library screen and a workout screen with a back button, forms that slide up from the bottom,
  a floating add button, tap-to-edit rows, and the phone's back gesture closes the form or returns
  to the library.

**Technology:** Java's built-in `com.sun.net.httpserver` for the backend (no frameworks, no
libraries, no database), and plain HTML, CSS and JavaScript for the frontend.

---

## Getting started

**Requirements:** JDK 8 or newer (`java -version` should work in a terminal).

| Platform | Command |
|---|---|
| Windows | double-click `run.bat` |
| macOS / Linux | `./run.sh` |

Then open **http://localhost:8080**.

To compile and run by hand:
```bash
cd backend
javac -d out src/com/fitplan/*.java src/com/fitplan/*/*.java
java -cp out com.fitplan.Main          # optional: add a port, e.g. 8081
```

On startup the console prints a sample workout, a quick demo of method overriding (each exercise
type prints and calculates differently).

---

## How it works

```
 Browser (index.html + app.js)                    Java backend
 ─────────────────────────────                    ────────────────────────────────────────────
  form submit ── fetch POST /api/exercises ──►    ApiServer      reads the form + the account cookie
                                                     │
                                                     ▼
                                                  WorkoutService  createExercise(): factory method
                                                     │            builds Cardio / HIIT / Strength / Yoga
                                                     ▼
                                                  User ─► Workout.addExercise(Exercise e)
                                                     │
                                                     ▼
                                                  WorkoutStore    saves everything to data/workouts.txt
  redraws the page ◄── JSON ── GET /api/workouts ── Workout.getTotalCalories()  (polymorphism)
```

1. The user fills in the add-exercise form; `app.js` sends it with `fetch` as form data.
2. `ApiServer` finds the account from the browser's cookie, takes its active profile, and passes the form to `WorkoutService`.
3. The factory method's `switch` creates the right subclass (for example `new Yoga(...)`) and
   returns it as an `Exercise` (upcasting).
4. The exercise is added to that profile's `Workout`, and `WorkoutStore` saves the file.
5. `app.js` asks for the workouts again. `getTotalCalories()` loops over the exercises and calls
   `caloriesBurned()` on each one, and each subclass's own version runs (runtime polymorphism).
6. The JSON comes back and `app.js` redraws the three panels.

### Accounts and profiles without a login
On a browser's first request the server creates an `Account` with a random 32-character id and
sends the id back in a cookie (`fitplan_user`, `HttpOnly`, kept for a year). The account starts
with one profile and a sample workout.

```
Account (one per browser, found from the cookie)
├── User "Krish"    ── Profile + workouts      ◄ active
└── User "Krishna"  ── Profile + workouts
```

Each profile is a `User`: its own `Profile` details and its own list of workouts. The account
remembers which profile is active, and every workout and exercise route works on that one only.
Asking for a workout of another profile or another browser gives `No workout with id ...`,
because `User.findWorkout()` only searches its own list.

---

## Project structure

```
backend/src/com/fitplan/
├── Main.java                    entry point: loads data, prints a demo, starts the server
├── interfaces/                  package com.fitplan.interfaces
│   ├── Timed.java               exercises measured by time
│   └── RepBased.java            exercises measured by sets x reps
├── model/                       package com.fitplan.model
│   ├── Exercise.java            abstract superclass of every exercise
│   ├── Cardio.java              extends Exercise implements Timed
│   ├── HIIT.java                extends Cardio (multilevel inheritance)
│   ├── Strength.java            extends Exercise implements RepBased
│   ├── Yoga.java                extends Exercise implements Timed
│   ├── Workout.java             a list of exercises; computes the totals
│   ├── Profile.java             immutable: weight, height, age, gender, goal, BMI
│   ├── Goal.java                enum of training goals, each with a label and a tip
│   ├── User.java                one person: a Profile and their own list of Workouts
│   ├── Account.java             one browser: its profiles (Users) and the active one
│   └── SplitTemplate.java       a premade split: days (static nested class) of exercise lambdas
├── service/                     package com.fitplan.service
│   ├── WorkoutService.java      business logic: accounts, profiles, workouts, exercises
│   └── TemplateCatalog.java     the premade splits and their form cues (static initializer)
├── storage/WorkoutStore.java    package com.fitplan.storage: saves and loads the text file
└── server/ApiServer.java        package com.fitplan.server: web server and REST API
frontend/
├── index.html                   page structure and forms
├── style.css                    styling
└── app.js                       calls the API and draws the page
Dockerfile                       container build used for deployment
run.sh / run.bat                 compile and run in one step
```

---

## Class design

```
Exercise (abstract)
├── Cardio        implements Timed
│   └── HIIT      inherits Timed from Cardio
├── Strength      implements RepBased
└── Yoga          implements Timed

Account ──has many──► User ──has a──► Profile ──has a──► Goal (enum)
                       └──has many──► Workout ──has many──► Exercise
```

- `Cardio` and `Yoga` are **Timed** (measured in minutes).
- `Strength` is **RepBased** (sets x reps). Its duration is *calculated* from the reps and rest time.
- `HIIT` extends `Cardio`, so it is also Timed (the interface is inherited).
- `Account`, `User`, `Profile` and `Workout` are joined by **composition** ("has a"), not inheritance.

---

## OOP concepts: where to find each one

### Module 1: Overview of Java
| Concept | Where |
|---|---|
| `main` method, classes | `Main.java` |
| Data types, operators | calorie formulas in `Cardio`, `Strength`, `Yoga`; BMI in `Profile.getBmi()` |
| Arrays | `Exercise[] sample` in `WorkoutService.addSampleWorkout()`; `Yoga.STYLES` |
| Loops (`for`, for-each) | `Workout.getTotalCalories()`, `Workout.removeExercise()`, `User.findWorkout()`, `Account.findUser()` |
| `if/else`, `switch`, ternary `?:` | `Exercise.intensityFactor()`, `Yoga.getMet()`, `WorkoutService.createExercise()`, `Strength.getDetails()` |

### Module 2: Classes and Methods
| Concept | Where |
|---|---|
| Class and object | every model class; `new Cardio(...)` in `WorkoutService` |
| Constructors | every model class |
| Constructor overloading + `this(...)` | `Exercise(name)` calls `Exercise(name, intensity)`; `Strength(name, sets, reps)`; `Workout(name)`; `Profile(weightKg)`; `User()` |
| `this` keyword | `this.name = name` in constructors |
| Method overloading | `Exercise.caloriesBurned()` / `caloriesBurned(double)`; `WorkoutService.createWorkout(user, name)` / `createWorkout(user, name, weight)` |
| Encapsulation | `private` fields with getters; validation in `setIntensity()`, `setDescription()` and in the `Workout` and `Profile` constructors |
| Immutable class | `Profile`: all fields `final`, no setters; saving a profile creates a new object |
| Access modifiers | `public`, `private`, `protected` (`name`, `metFormula()`) |
| `static` variables and methods | `Exercise.nextId`, `User.nextId`, `getTotalCreated()`, `DEFAULT_BODY_WEIGHT`, `WorkoutService.isValidAccountId()` |
| `final` variables | `private final int id`, constants such as `SECONDS_PER_REP`, `MAX_PROFILES`, `MAX_ACCOUNTS` |
| Passing and returning objects | `createExercise()` returns an `Exercise`; `Workout.addExercise(Exercise e)`; service methods take an `Account` or `User` |

### Module 3: Inheritance
| Concept | Where |
|---|---|
| Single inheritance (`extends`) | `Cardio`, `Strength`, `Yoga` extend `Exercise` |
| Multilevel inheritance | `Exercise -> Cardio -> HIIT` |
| `super(...)` constructor call | first line of every subclass constructor |
| `super.method()` | `HIIT.caloriesBurned()` calls `super.caloriesBurned()`; `HIIT.getDetails()` |
| Method overriding (`@Override`) | `caloriesBurned()`, `getDurationMinutes()`, `getType()`, `getDetails()`, `toString()` |
| Abstract class and abstract methods | `Exercise` (`caloriesBurned`, `getDurationMinutes`, `getType`, `getDetails`) |
| `final` method | `Exercise.getId()` cannot be overridden |
| Runtime polymorphism | `Workout.getTotalCalories()` calls `e.caloriesBurned()`; the subclass version runs |
| Upcasting | `Exercise[] sample = { new Cardio(...), ... }`; the return type of `createExercise()` |
| `Object` class / `toString()` | `Exercise.toString()` and `Profile.toString()` override `Object.toString()` |
| Composition ("has a") | `Account` has a list of `User`s; `User` has a `Profile` and a list of `Workout`s; `Workout` has a list of `Exercise`s |

### Module 3: Packages and Interfaces
| Concept | Where |
|---|---|
| Packages | `com.fitplan.model`, `.interfaces`, `.service`, `.storage`, `.server` |
| `import` | top of every file, e.g. `import com.fitplan.interfaces.Timed;` |
| Defining an interface | `Timed`, `RepBased` |
| Implementing an interface | `Cardio implements Timed`, `Strength implements RepBased` |
| `extends` and `implements` together | `class Cardio extends Exercise implements Timed` |
| Interface constant | `Timed.MAX_MINUTES` |
| Default method | `Timed.formatDuration()`, `RepBased.getTotalReps()` |
| Static interface method | `Timed.isValidMinutes()` (used in the `Cardio` and `Yoga` constructors) |
| `instanceof` with an interface | `Workout.getTimedCount()` |
| Downcasting after `instanceof` | `WorkoutStore.toLine()`: `(HIIT) e`, `(Strength) e` to reach subclass getters |
| Exception handling | constructors throw `IllegalArgumentException`; `ApiServer.handle()` catches it and sends the message to the browser |

### Beyond the syllabus
| Concept | Where |
|---|---|
| File writing (`PrintWriter`) and reading (`BufferedReader`) | `WorkoutStore.save()`, `WorkoutStore.loadInto()` |
| try-with-resources | both of the above: the file is closed automatically |
| Checked exceptions (`throws IOException`) | `WorkoutStore.save()`, caught in `WorkoutService.save()` |
| Recovering from an exception | `loadInto()` skips a broken line instead of failing the whole load |
| `enum` with fields and a constructor | `Goal`: `HYPERTROPHY("Hypertrophy", tip)`; `Goal.valueOf()` in `Goal.fromName()` |
| Collections: `ArrayList`, `HashMap`, `LinkedHashMap` | profile and workout lists, form data, the account map in `WorkoutService` |
| Anonymous inner class | the `LinkedHashMap` in `WorkoutService` overrides `removeEldestEntry()` to keep at most 500 accounts |
| Lambdas and a functional interface | each route in `ApiServer` is a lambda for its `Action` interface |
| Varargs | `WorkoutStore.join(Object... parts)` |
| Static nested class | `SplitTemplate.Day`: a day only exists inside a split |
| Static initializer block | `TemplateCatalog` fills its splits and cues in `static { ... }` when the class loads |
| `Supplier<Exercise>` lambdas | each premade exercise is `() -> new Strength(...)`, so every use builds new objects |
| Method chaining (returning `this`) | `day("Push Day").add(...).add(...)` in `TemplateCatalog` |
| Unmodifiable collection | `TemplateCatalog.getAll()` returns `Collections.unmodifiableList(...)` |
| Private constructor (utility class) | `TemplateCatalog`: only static members, no objects |

---

## Premade splits: the evidence

The splits follow what training studies and meta-analyses have found, not habit:

| Finding | How the splits use it |
|---|---|
| Muscle growth rises with weekly sets; 10 or more hard sets per muscle a week gave the most growth [1] | Every muscle in the muscle-building splits gets 10-18 sets a week |
| Training a muscle twice a week builds more than once a week [2] | Push Pull Legs and Arnold run twice (six days); Upper / Lower runs twice (four days) |
| Size grows across a wide range of loads when sets end near failure, but strength gains need heavy loads [3] | 8-15 reps for size, 4-6 reps on the big lifts in the strength split |
| Longer rest (3 min vs 1 min) gave more strength and size in trained men [4] | The strength split tells you to rest about 3 minutes on the big lifts |
| Seated leg curls grew the hamstrings more than lying curls [5]; overhead triceps extensions grew the triceps more than pushdowns [6] | Seated leg curls and overhead extensions are the isolation picks |
| Lifting during a diet protects muscle, but a deficit over about 500 kcal a day stops lean-mass gains [7]; 10 or more weekly sets per muscle showed little to no lean-mass loss [8] | The fat-loss split is mostly lifting, about 9 sets per big muscle, plus two cardio days, and asks for a moderate deficit |
| Adults should do muscle-strengthening work for all major muscle groups on 2 or more days a week [9] | The Full Body split covers every major group and runs two or three times a week |

**Weekly hard sets per muscle** (a set counts 1 for the muscle the exercise targets and 0.5 for a
muscle that only assists, the counting that best fitted hypertrophy data in [10]):

| Split | Chest | Back | Shoulders (front / side / rear) | Triceps | Biceps | Quads | Hamstrings | Glutes | Calves |
|---|---|---|---|---|---|---|---|---|---|
| Push Pull Legs, 6 days | 12 | 18 | 12 / 11 / 11 | 15 | 15 | 12 | 12 | 12 | 10 |
| Arnold Split, 6 days | 16 | 16 | 12 / 11 / 9 | 15 | 14 | 12 | 12 | 12 | 10 |
| Upper / Lower, 4 days | 10 | 17 | 12 / 9 / 10 | 11 | 7 | 12 | 9 | 9 | 8 |
| Fat-loss, 3 lifting days | 9 | 9 | 9 / 7 / 2 | 10 | 7.5 | 9 | 9 | 9 | 9 |
| Full Body, 3 days | 9 | 9 | 10.5 / 3 / 0 | 7.5 | 4.5 | 9 | 9 | 9 | 0 |

The strength split puts its sets into the four big lifts, so arms and calves sit a little lower;
the fat-loss split aims to keep muscle rather than build it; and Full Body is a beginner session
that trains every major group through compound lifts. Starting weights are only a guide: change
them to a weight you can lift for the given reps with one or two reps left.

**Sources**

1. Schoenfeld, Ogborn, Krieger (2017). Dose-response relationship between weekly resistance training volume and increases in muscle mass. *J Sports Sci* 35(11). [doi:10.1080/02640414.2016.1210197](https://doi.org/10.1080/02640414.2016.1210197)
2. Schoenfeld, Ogborn, Krieger (2016). Effects of resistance training frequency on measures of muscle hypertrophy. *Sports Med* 46(11). [doi:10.1007/s40279-016-0543-8](https://doi.org/10.1007/s40279-016-0543-8)
3. Schoenfeld, Grgic, Ogborn, Krieger (2017). Strength and hypertrophy adaptations between low- vs. high-load resistance training. *J Strength Cond Res* 31(12). [doi:10.1519/JSC.0000000000002200](https://doi.org/10.1519/JSC.0000000000002200)
4. Schoenfeld et al. (2016). Longer interset rest periods enhance muscle strength and hypertrophy in resistance-trained men. *J Strength Cond Res* 30(7). [PubMed 26605807](https://pubmed.ncbi.nlm.nih.gov/26605807/)
5. Maeo et al. (2021). Greater hamstrings muscle hypertrophy after training at long versus short muscle lengths. *Med Sci Sports Exerc* 53(4). [doi:10.1249/MSS.0000000000002523](https://doi.org/10.1249/MSS.0000000000002523)
6. Maeo et al. (2023). Triceps brachii hypertrophy is substantially greater after elbow extension training performed in the overhead versus neutral arm position. *Eur J Sport Sci* 23(7). [doi:10.1080/17461391.2022.2100279](https://doi.org/10.1080/17461391.2022.2100279)
7. Murphy, Koehler (2022). Energy deficiency impairs resistance training gains in lean mass but not strength. *Scand J Med Sci Sports* 32(1). [doi:10.1111/sms.14075](https://doi.org/10.1111/sms.14075)
8. Roth, Schoenfeld, Behringer (2022). Lean mass sparing in resistance-trained athletes during caloric restriction: the role of resistance training volume. *Eur J Appl Physiol* 122(5). [doi:10.1007/s00421-022-04896-5](https://doi.org/10.1007/s00421-022-04896-5)
9. World Health Organization (2020). Guidelines on physical activity and sedentary behaviour. [who.int](https://www.who.int/publications/i/item/9789240015128)
10. Pelland et al. (2024). The resistance training dose-response: meta-regressions exploring the effects of weekly volume and frequency on muscle hypertrophy and strength gain. Preprint, [SportRxiv](https://sportrxiv.org/index.php/server/preprint/view/460)

---

## Calorie model

All calories come from the standard formula **calories = MET x body weight (kg) x time (hours)**
(`Exercise.metFormula()`). Each subclass overrides `caloriesBurned()` with its own MET value:

| Class | Formula |
|---|---|
| Cardio | MET 8 x intensity factor (low 0.8, medium 1.0, high 1.25) |
| HIIT | Cardio's result (through `super`) x 1.15 afterburn bonus |
| Strength | MET 5 x intensity factor, plus total reps x kg lifted x 0.002 |
| Yoga | MET by style: Hatha 2.5, Vinyasa 3.0, Power 4.0 |

Strength duration is calculated as total reps x 4 s plus 60 s of rest per set, rounded to minutes.
BMI is weight (kg) / height (m)², with the usual categories (under 18.5, 18.5-25, 25-30, 30+).

**Input limits** (checked in the constructors and reported in the browser):

| Field | Allowed |
|---|---|
| Minutes | 1-180 |
| HIIT rounds | 1-50 |
| Sets / reps | 1-20 / 1-100 |
| Weight lifted | 0-500 kg (0 = bodyweight exercise) |
| Body weight | 20-300 kg |
| Height / age | 100-250 cm / 10-100 (both optional) |
| Names | up to 60 characters (profile name up to 40) |
| Exercise description | up to 200 characters (optional) |
| Yoga style | Hatha, Vinyasa or Power |

---

## REST API

All routes act on the browser's account, identified by the `fitplan_user` cookie (created
automatically). Profile, workout and exercise routes act on the account's **active** profile.
POST bodies are standard form data (`application/x-www-form-urlencoded`); responses are JSON, and
errors come back as `{"error": "..."}` with status 400.

| Method | Path | Description |
|---|---|---|
| GET | `/api/profiles` | every profile on this browser: `id`, `name`, `goalLabel`, `workouts`, `active` |
| POST | `/api/profiles` | create a profile and switch to it: same fields as `/api/profile` (`name` required) |
| POST | `/api/profiles/switch` | make another profile active: `id` |
| POST | `/api/profiles/delete` | delete a profile and its workouts: `id` (not the last one) |
| GET | `/api/profile` | the active profile, with BMI and the goal's tip |
| POST | `/api/profile` | edit the active profile: `name`, `age`, `gender`, `height`, `weight`, `goal` |
| GET | `/api/templates` | the premade splits, each day with its exercises and totals for the active profile's weight |
| POST | `/api/templates` | add a split to the active profile: `key` (e.g. `ppl`); one workout per day |
| GET | `/api/workouts` | all workouts, with exercises and totals |
| POST | `/api/workouts` | create a workout: `name` (uses the profile's weight) |
| POST | `/api/workouts/delete` | delete a workout: `id` |
| POST | `/api/exercises` | add an exercise: `workoutId`, `type`, `name` + the fields for that type |
| POST | `/api/exercises/update` | edit an exercise: `workoutId`, `exerciseId` + the same fields |
| POST | `/api/exercises/delete` | remove an exercise: `workoutId`, `exerciseId` |

Every exercise also takes an optional `description`. Fields by exercise type: cardio `intensity`, `minutes`; hiit `minutes`, `rounds`;
strength `intensity`, `sets`, `reps`, `weightLifted`; yoga `style`, `minutes`.

---

## Data storage

Everything is saved to `backend/data/workouts.txt` after every change, one record per line. Text
is URL-encoded so a `|` in a name cannot break the format:

```
account|a0e13ecae817aeeb603af26a769f2442|0
profile|Krish|19|male|178.0|70.4|HYPERTROPHY
workout|Full+Body+Monday|70.4
cardio|Treadmill+Run|medium|20
strength|Bench+Press|high|4|10|50.0|Lower+the+bar+to+mid-chest
profile|Krishna|0||0.0|65.0|FAT_LOSS
workout|Krishna+Cardio|65.0
```

An `account` line holds the cookie id and the position of the active profile. Each `profile` line
starts a new profile in that account, workout lines belong to the profile above them, and exercise
lines to the workout above them. An exercise line can end with an optional description. The file is written to a temporary file first and then swapped in, so a crash in
the middle of a save cannot leave a half-written file. When loading, a broken line is skipped with
a warning on the console.

---

## Deployment

The live site runs on [Render](https://render.com) from the included `Dockerfile`, and every push
to `main` redeploys it automatically. The server reads the `PORT` environment variable that Render
sets, and marks its cookie `Secure` when the request came in over HTTPS.

---

## Known limitations

- **Data on the free hosting plan is temporary.** Render's free plan resets the disk on every
  deploy, so the live site starts empty after each push. Locally the data stays until you delete
  `backend/data/`.
- **Data belongs to the browser, not the person.** Without a login, another browser or device, or
  clearing cookies, means starting fresh. Anyone using the same browser can open every profile on it.
- **At most 500 accounts and 10 profiles per account.** When a new browser arrives, the least
  recently active account is removed. This keeps the file small, but a burst of new visitors could
  push older accounts out.

---

## File-by-file guide

- **Exercise.java**: the blueprint every exercise follows. It is abstract, so a plain "Exercise"
  cannot be created; it makes every subclass say how it burns calories and how long it takes. It
  holds what all exercises share: an id from a static counter, the name, the intensity and the MET
  formula.
- **Cardio / Yoga**: time-based exercises. They implement `Timed`, provide `getMinutes()`, and get
  `formatDuration()` for free from the interface's default method.
- **HIIT**: a special kind of Cardio. It reuses Cardio's calorie formula through `super` and adds 15%.
- **Strength**: rep-based, implementing `RepBased`. It has two constructors, for weighted and
  bodyweight exercises.
- **Workout**: a list of exercises. Its totals loop over the list without knowing which subclass
  each item is; that is polymorphism.
- **Profile / Goal**: who is training. `Profile` checks every value in its constructor and works
  out the BMI; `Goal` is an enum, so a goal can only be one of five fixed values.
- **User**: one person (one profile on screen), holding a `Profile` and a list of `Workout`s.
  Changing the profile weight updates every workout's weight, and `findWorkout()` only searches the
  user's own workouts.
- **Account**: one browser. It holds up to 10 `User`s, remembers the active one, and refuses to
  delete the last.
- **SplitTemplate / TemplateCatalog**: the premade splits. Each day keeps its exercises as lambdas,
  so adding a split builds brand-new `Exercise` objects for that profile, with a form cue as the
  description.
- **WorkoutService**: the business logic. It keeps all accounts in a map, creates, switches and
  deletes profiles, creates the right exercise subclass (factory method), gives a new browser a
  sample workout, and saves after every change.
- **WorkoutStore**: turns accounts, profiles, workouts and exercises into lines of text and back. It uses
  `instanceof` to find each exercise's real class, so it knows which fields to write.
- **ApiServer**: the bridge between the browser and Java. It finds the account from the cookie, maps
  each URL to a service method, and converts the results to JSON.
- **Main**: loads the saved data, prints a sample workout to the console, and starts the server.
- **app.js**: sends form data with `fetch`, receives JSON and draws the three panels: the profile
  switcher, workout library and premade splits; the selected workout or split preview; and the
  forms. On a phone it switches between the library and workout screens and opens the forms as a
  bottom sheet, using the browser history so the back button works.
