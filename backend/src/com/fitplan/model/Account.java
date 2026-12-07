package com.fitplan.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything one browser owns. There is no login: the browser keeps the account's
 * random id in a cookie. An account holds one or more profiles (Users), and
 * remembers which one is active, i.e. whose workouts are on screen.
 */
public class Account {

    public static final int MAX_PROFILES = 10;

    private final String id;
    private final List<User> users = new ArrayList<User>();
    private User active;

    public Account(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("Account needs an id");
        }
        this.id = id;
    }

    public String getId() { return id; }
    public List<User> getUsers() { return users; }

    /** The profile whose workouts are shown. Creates a first one if there is none yet. */
    public User getActiveUser() {
        if (active == null) {
            if (users.isEmpty()) {
                addUser(new User());
            }
            active = users.get(0);
        }
        return active;
    }

    /** Adds a profile. The very first profile becomes the active one. */
    public User addUser(User u) {
        if (users.size() >= MAX_PROFILES) {
            throw new IllegalArgumentException("You can have at most " + MAX_PROFILES + " profiles");
        }
        users.add(u);
        if (active == null) {
            active = u;
        }
        return u;
    }

    public User findUser(int userId) {
        for (User u : users) {
            if (u.getId() == userId) {
                return u;
            }
        }
        throw new IllegalArgumentException("No profile with id " + userId);
    }

    public User switchTo(int userId) {
        active = findUser(userId);
        return active;
    }

    /** Deletes a profile and its workouts. The last profile can't be deleted. */
    public void removeUser(int userId) {
        User u = findUser(userId);
        if (users.size() == 1) {
            throw new IllegalArgumentException("You need at least one profile");
        }
        users.remove(u);
        if (active == u) {
            active = users.get(0);
        }
    }
}
