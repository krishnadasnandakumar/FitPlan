package com.fitplan.server;

import com.fitplan.interfaces.RepBased;
import com.fitplan.interfaces.Timed;
import com.fitplan.model.*;
import com.fitplan.service.WorkoutService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The BACKEND web server, using Java's built-in HttpServer (no libraries needed).
 * It turns HTTP requests from the browser into calls on WorkoutService,
 * and sends back JSON. It also serves the frontend files.
 */
public class ApiServer {

    private final WorkoutService service;
    private final File frontendDir;
    private final int port;

    public ApiServer(WorkoutService service, File frontendDir, int port) {
        this.service = service;
        this.frontendDir = frontendDir;
        this.port = port;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // GET  /api/workouts -> list all workouts
        // POST /api/workouts -> create a workout (name, weight)
        server.createContext("/api/workouts", ex -> handle(ex, () -> {
            if ("POST".equals(ex.getRequestMethod())) {
                Map<String, String> f = readForm(ex);
                Workout w = service.createWorkout(f.get("name"));   // uses the profile's weight
                send(ex, 201, workoutJson(w));
            } else {
                send(ex, 200, workoutsJson(service.getAllWorkouts()));
            }
        }));

        // GET  /api/profile -> the profile
        // POST /api/profile -> save it (name, age, gender, height, weight, goal)
        server.createContext("/api/profile", ex -> handle(ex, () -> {
            if ("POST".equals(ex.getRequestMethod())) {
                Map<String, String> f = readForm(ex);
                Profile p = service.updateProfile(new Profile(f.get("name"), toInt(f.get("age"), 0),
                        f.get("gender"), toDouble(f.get("height"), 0), toDouble(f.get("weight"), -1),
                        Goal.fromName(f.get("goal"))));
                send(ex, 200, profileJson(p));
            } else {
                send(ex, 200, profileJson(service.getProfile()));
            }
        }));

        // POST /api/workouts/delete -> delete a workout (id)
        server.createContext("/api/workouts/delete", ex -> handle(ex, () -> {
            service.deleteWorkout(toInt(readForm(ex).get("id"), -1));
            send(ex, 200, "{\"ok\":true}");
        }));

        // POST /api/exercises -> add an exercise to a workout
        server.createContext("/api/exercises", ex -> handle(ex, () -> {
            Map<String, String> f = readForm(ex);
            service.addExercise(toInt(f.get("workoutId"), -1), exerciseFromForm(f));
            send(ex, 201, "{\"ok\":true}");
        }));

        // POST /api/exercises/update -> replace an exercise with an edited one (workoutId, exerciseId + fields)
        server.createContext("/api/exercises/update", ex -> handle(ex, () -> {
            Map<String, String> f = readForm(ex);
            service.updateExercise(toInt(f.get("workoutId"), -1), toInt(f.get("exerciseId"), -1),
                    exerciseFromForm(f));
            send(ex, 200, "{\"ok\":true}");
        }));

        // POST /api/exercises/delete -> remove an exercise (workoutId, exerciseId)
        server.createContext("/api/exercises/delete", ex -> handle(ex, () -> {
            Map<String, String> f = readForm(ex);
            service.removeExercise(toInt(f.get("workoutId"), -1), toInt(f.get("exerciseId"), -1));
            send(ex, 200, "{\"ok\":true}");
        }));

        // Everything else -> frontend files (index.html, style.css, app.js)
        server.createContext("/", this::serveStatic);

        server.start();
        System.out.println("FitPlan running at http://localhost:" + port);
    }

    // ===================== helper methods =====================

    /** Builds the right Exercise subclass from the form fields (add and edit share this). */
    private Exercise exerciseFromForm(Map<String, String> f) {
        return service.createExercise(
                f.get("type"), f.get("name"), f.get("intensity"),
                toInt(f.get("minutes"), 0), toInt(f.get("sets"), 0), toInt(f.get("reps"), 0),
                toDouble(f.get("weightLifted"), 0), f.get("style"), toInt(f.get("rounds"), 0));
    }

    /** Small functional interface so each route can be written as a lambda. */
    private interface Action { void run() throws Exception; }

    /** Runs a route and turns exceptions into JSON error messages for the frontend. */
    private void handle(HttpExchange ex, Action action) throws IOException {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            send(ex, 400, "{\"error\":" + q(e.getMessage()) + "}");
        } catch (Exception e) {
            send(ex, 500, "{\"error\":" + q("Server error: " + e.getMessage()) + "}");
        }
    }

    private void serveStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        File file = new File(frontendDir, path).getCanonicalFile();
        if (!file.getPath().startsWith(frontendDir.getCanonicalPath()) || !file.isFile()) {
            sendRaw(ex, 404, "text/plain", "404 Not Found".getBytes("UTF-8"));
            return;
        }
        String type = path.endsWith(".css") ? "text/css"
                : path.endsWith(".js") ? "application/javascript" : "text/html";
        sendRaw(ex, 200, type, Files.readAllBytes(file.toPath()));
    }

    /** Reads form data sent by the browser, e.g. "name=Leg+Day&weight=70". */
    private Map<String, String> readForm(HttpExchange ex) throws IOException {
        BufferedReader r = new BufferedReader(new InputStreamReader(ex.getRequestBody(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        Map<String, String> map = new HashMap<String, String>();
        for (String pair : sb.toString().split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], "UTF-8"), URLDecoder.decode(kv[1], "UTF-8").trim());
            }
        }
        return map;
    }

    private void send(HttpExchange ex, int status, String json) throws IOException {
        sendRaw(ex, status, "application/json", json.getBytes("UTF-8"));
    }

    private void sendRaw(HttpExchange ex, int status, String type, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static int toInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (Exception e) { return fallback; }
    }

    private static double toDouble(String s, double fallback) {
        try { return Double.parseDouble(s); } catch (Exception e) { return fallback; }
    }

    /** Makes a Java String safe to put inside JSON. */
    private static String q(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ") + "\"";
    }

    private static String exerciseJson(Exercise e, double bodyWeight) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"id\":").append(e.getId())
          .append(",\"type\":").append(q(e.getType()))
          .append(",\"name\":").append(q(e.getName()))
          .append(",\"details\":").append(q(e.getDetails()))
          .append(",\"intensity\":").append(q(e.getIntensity()))
          .append(",\"timed\":").append(e instanceof Timed)
          .append(",\"minutes\":").append(e.getDurationMinutes())
          .append(",\"calories\":").append(Math.round(e.caloriesBurned(bodyWeight)));
        // The raw values the edit form needs, read through the interfaces / subclasses
        if (e instanceof RepBased) {
            RepBased r = (RepBased) e;
            sb.append(",\"sets\":").append(r.getSets()).append(",\"reps\":").append(r.getReps());
        }
        if (e instanceof Strength) sb.append(",\"weightLifted\":").append(((Strength) e).getWeightLifted());
        if (e instanceof HIIT) sb.append(",\"rounds\":").append(((HIIT) e).getRounds());
        if (e instanceof Yoga) sb.append(",\"style\":").append(q(((Yoga) e).getStyle()));
        return sb.append("}").toString();
    }

    private static String profileJson(Profile p) {
        return "{\"name\":" + q(p.getName())
                + ",\"age\":" + p.getAge()
                + ",\"gender\":" + q(p.getGender())
                + ",\"height\":" + p.getHeightCm()
                + ",\"weight\":" + p.getWeightKg()
                + ",\"goal\":" + q(p.getGoal().name())
                + ",\"goalLabel\":" + q(p.getGoal().getLabel())
                + ",\"goalTip\":" + q(p.getGoal().getTip())
                + ",\"bmi\":" + (p.hasHeight() ? String.format(java.util.Locale.ROOT, "%.1f", p.getBmi()) : "null")
                + ",\"bmiCategory\":" + q(p.getBmiCategory()) + "}";
    }

    private static String workoutJson(Workout w) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"id\":").append(w.getId())
          .append(",\"name\":").append(q(w.getName()))
          .append(",\"weight\":").append(w.getBodyWeightKg())
          .append(",\"totalCalories\":").append(Math.round(w.getTotalCalories()))
          .append(",\"totalMinutes\":").append(w.getTotalMinutes())
          .append(",\"timedCount\":").append(w.getTimedCount())
          .append(",\"exercises\":[");
        List<Exercise> list = w.getExercises();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(exerciseJson(list.get(i), w.getBodyWeightKg()));
        }
        return sb.append("]}").toString();
    }

    private static String workoutsJson(List<Workout> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(workoutJson(list.get(i)));
        }
        return sb.append("]").toString();
    }
}
