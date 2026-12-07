package com.fitplan.server;

import com.fitplan.interfaces.RepBased;
import com.fitplan.interfaces.Timed;
import com.fitplan.model.*;
import com.fitplan.service.TemplateCatalog;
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

        // Every /api route works on ONE account, found from the browser's cookie, and on
        // that account's ACTIVE profile ("user"). See handle() and currentAccount() below.

        // GET  /api/workouts -> list this user's workouts
        // POST /api/workouts -> create a workout (name)
        server.createContext("/api/workouts", ex -> handle(ex, (account, user) -> {
            if ("POST".equals(ex.getRequestMethod())) {
                Map<String, String> f = readForm(ex);
                Workout w = service.createWorkout(user, f.get("name"));   // uses the profile's weight
                send(ex, 201, workoutJson(w));
            } else {
                send(ex, 200, workoutsJson(user.getWorkouts()));
            }
        }));

        // GET  /api/profiles -> every profile on this browser, and which one is active
        // POST /api/profiles -> create a new profile (same fields as /api/profile) and switch to it
        server.createContext("/api/profiles", ex -> handle(ex, (account, user) -> {
            if ("POST".equals(ex.getRequestMethod())) {
                service.createProfile(account, profileFromForm(readForm(ex)));
                send(ex, 201, profilesJson(account));
            } else {
                send(ex, 200, profilesJson(account));
            }
        }));

        // POST /api/profiles/switch -> make another profile active (id)
        server.createContext("/api/profiles/switch", ex -> handle(ex, (account, user) -> {
            service.switchProfile(account, toInt(readForm(ex).get("id"), -1));
            send(ex, 200, profilesJson(account));
        }));

        // POST /api/profiles/delete -> delete a profile and its workouts (id)
        server.createContext("/api/profiles/delete", ex -> handle(ex, (account, user) -> {
            service.deleteProfile(account, toInt(readForm(ex).get("id"), -1));
            send(ex, 200, profilesJson(account));
        }));

        // GET  /api/profile -> the active profile
        // POST /api/profile -> edit it (name, age, gender, height, weight, goal)
        server.createContext("/api/profile", ex -> handle(ex, (account, user) -> {
            if ("POST".equals(ex.getRequestMethod())) {
                Profile p = service.updateProfile(user, profileFromForm(readForm(ex)));
                send(ex, 200, profileJson(p));
            } else {
                send(ex, 200, profileJson(user.getProfile()));
            }
        }));

        // GET  /api/templates -> the premade splits, with each day's exercises and totals
        //                       worked out for the active profile's weight
        // POST /api/templates -> add a split to the active profile (key); one workout per day
        server.createContext("/api/templates", ex -> handle(ex, (account, user) -> {
            if ("POST".equals(ex.getRequestMethod())) {
                List<Workout> added = service.addTemplate(user, readForm(ex).get("key"));
                send(ex, 201, workoutsJson(added));
            } else {
                send(ex, 200, templatesJson(user));
            }
        }));

        // POST /api/workouts/delete -> delete a workout (id)
        server.createContext("/api/workouts/delete", ex -> handle(ex, (account, user) -> {
            service.deleteWorkout(user, toInt(readForm(ex).get("id"), -1));
            send(ex, 200, "{\"ok\":true}");
        }));

        // POST /api/exercises -> add an exercise to a workout
        server.createContext("/api/exercises", ex -> handle(ex, (account, user) -> {
            Map<String, String> f = readForm(ex);
            service.addExercise(user, toInt(f.get("workoutId"), -1), exerciseFromForm(f));
            send(ex, 201, "{\"ok\":true}");
        }));

        // POST /api/exercises/update -> replace an exercise with an edited one (workoutId, exerciseId + fields)
        server.createContext("/api/exercises/update", ex -> handle(ex, (account, user) -> {
            Map<String, String> f = readForm(ex);
            service.updateExercise(user, toInt(f.get("workoutId"), -1), toInt(f.get("exerciseId"), -1),
                    exerciseFromForm(f));
            send(ex, 200, "{\"ok\":true}");
        }));

        // POST /api/exercises/delete -> remove an exercise (workoutId, exerciseId)
        server.createContext("/api/exercises/delete", ex -> handle(ex, (account, user) -> {
            Map<String, String> f = readForm(ex);
            service.removeExercise(user, toInt(f.get("workoutId"), -1), toInt(f.get("exerciseId"), -1));
            send(ex, 200, "{\"ok\":true}");
        }));

        // Everything else -> frontend files (index.html, style.css, app.js)
        server.createContext("/", this::serveStatic);

        server.start();
        System.out.println("FitPlan running at http://localhost:" + port);
    }

    // ===================== helper methods =====================

    private static Profile profileFromForm(Map<String, String> f) {
        return new Profile(f.get("name"), toInt(f.get("age"), 0), f.get("gender"),
                toDouble(f.get("height"), 0), toDouble(f.get("weight"), -1), Goal.fromName(f.get("goal")));
    }

    /** Builds the right Exercise subclass from the form fields (add and edit share this). */
    private Exercise exerciseFromForm(Map<String, String> f) {
        Exercise e = service.createExercise(
                f.get("type"), f.get("name"), f.get("intensity"),
                toInt(f.get("minutes"), 0), toInt(f.get("sets"), 0), toInt(f.get("reps"), 0),
                toDouble(f.get("weightLifted"), 0), f.get("style"), toInt(f.get("rounds"), 0));
        e.setDescription(f.get("description"));
        return e;
    }

    /** Small functional interface so each route can be written as a lambda
     *  that gets the browser's account and its active profile. */
    private interface Action { void run(Account account, User user) throws Exception; }

    private static final String COOKIE = "fitplan_user";

    /**
     * Runs a route for the user this browser belongs to, and turns exceptions
     * into JSON error messages for the frontend.
     */
    private void handle(HttpExchange ex, Action action) throws IOException {
        try {
            Account account = currentAccount(ex);
            action.run(account, account.getActiveUser());
        } catch (IllegalArgumentException e) {
            send(ex, 400, "{\"error\":" + q(e.getMessage()) + "}");
        } catch (Exception e) {
            send(ex, 500, "{\"error\":" + q("Server error: " + e.getMessage()) + "}");
        }
    }

    /**
     * NO LOGIN: the browser keeps a random account id in a cookie.
     * - known id      -> that account (all its profiles)
     * - no / bad id   -> a new account with a new id, sent back in a Set-Cookie header
     * - valid but unknown id (e.g. the server's data was reset) -> a new account with that same id
     */
    private Account currentAccount(HttpExchange ex) {
        String id = readCookie(ex, COOKIE);
        if (WorkoutService.isValidAccountId(id)) {
            Account a = service.findAccount(id);
            return a != null ? a : service.createAccount(id);
        }
        id = service.newAccountId();
        // HttpOnly: page scripts can't read it. Max-Age: kept for a year.
        String cookie = COOKIE + "=" + id + "; Path=/; Max-Age=31536000; HttpOnly; SameSite=Lax";
        if ("https".equals(ex.getRequestHeaders().getFirst("X-Forwarded-Proto"))) {
            cookie += "; Secure";   // on Render the site is https, so only send it over https
        }
        ex.getResponseHeaders().add("Set-Cookie", cookie);
        return service.createAccount(id);
    }

    /** Finds one cookie in the "Cookie: a=1; b=2" request header, or null. */
    private static String readCookie(HttpExchange ex, String name) {
        List<String> headers = ex.getRequestHeaders().get("Cookie");
        if (headers == null) return null;
        for (String header : headers) {
            for (String part : header.split(";")) {
                String[] kv = part.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals(name)) {
                    return kv[1];
                }
            }
        }
        return null;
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
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') sb.append('\\').append(c);
            else if (c < 0x20) sb.append(' ');          // newlines, tabs... become spaces
            else sb.append(c);
        }
        return sb.append('"').toString();
    }

    private static String exerciseJson(Exercise e, double bodyWeight) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"id\":").append(e.getId())
          .append(",\"type\":").append(q(e.getType()))
          .append(",\"name\":").append(q(e.getName()))
          .append(",\"details\":").append(q(e.getDetails()))
          .append(",\"description\":").append(q(e.getDescription()))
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

    /** Each day is built as a throwaway Workout (never stored) just to get its totals. */
    private static String templatesJson(User user) {
        StringBuilder sb = new StringBuilder("[");
        List<SplitTemplate> all = TemplateCatalog.getAll();
        for (int i = 0; i < all.size(); i++) {
            SplitTemplate t = all.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"key\":").append(q(t.getKey()))
              .append(",\"name\":").append(q(t.getName()))
              .append(",\"code\":").append(q(t.getCode()))
              .append(",\"description\":").append(q(t.getDescription()))
              .append(",\"goal\":").append(q(t.getGoal().name()))
              .append(",\"goalLabel\":").append(q(t.getGoal().getLabel()))
              .append(",\"days\":[");
            List<SplitTemplate.Day> days = t.getDays();
            for (int d = 0; d < days.size(); d++) {
                if (d > 0) sb.append(",");
                sb.append(workoutJson(days.get(d).build(user.getProfile().getWeightKg())));
            }
            sb.append("]}");
        }
        return sb.append("]").toString();
    }

    private static String profilesJson(Account a) {
        StringBuilder sb = new StringBuilder("[");
        List<User> users = a.getUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            Profile p = u.getProfile();
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(u.getId())
              .append(",\"name\":").append(q(p.getName()))
              .append(",\"goalLabel\":").append(q(p.getGoal().getLabel()))
              .append(",\"workouts\":").append(u.getWorkouts().size())
              .append(",\"active\":").append(u == a.getActiveUser())
              .append("}");
        }
        return sb.append("]").toString();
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
