package service;

import algo.BFS;
import ds.Graph;
import ds.HashTable;
import model.User;

/**
 * SocialNetwork: the service layer. It validates input, enforces the rules
 * (no duplicates, no self-friendship, both-way friendships) and coordinates
 * HashTable (find users), Graph (friendships) and BFS (shortest path).
 *
 * Problems are reported with IllegalArgumentException carrying a readable
 * message; the UI (Main) catches it and prints it. This class never prints.
 *
 * Anywhere a user is asked for, the caller may give a USERNAME or a numeric ID.
 */
public class SocialNetwork {

    private final HashTable usernameIndex = new HashTable();   // username -> User
    private final Graph graph = new Graph();                   // friendships
    private User[] usersById = new User[16];                   // id -> User (direct index)

    // ---------------------------------------------------------------- 1. Register
    public User registerUser(String username, String fullName, String city, String bio) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        String key = username.trim().toLowerCase();
        if (!key.matches("[a-z0-9_]{3,20}") || !key.matches(".*[a-z_].*")) {
            throw new IllegalArgumentException(
                "Username must be 3-20 characters (letters, digits, underscore) and not only digits.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (usernameIndex.containsKey(key)) {
            throw new IllegalArgumentException("Username '" + key + "' is already taken.");
        }

        int id = graph.addVertex();                       // graph hands out the next ID
        User user = new User(id, key, fullName, city, bio);
        if (id >= usersById.length) {
            User[] bigger = new User[usersById.length * 2];
            for (int i = 0; i < usersById.length; i++) {
                bigger[i] = usersById[i];
            }
            usersById = bigger;
        }
        usersById[id] = user;
        usernameIndex.put(key, user);
        return user;
    }

    // ------------------------------------------------------------- 2/3. Find users
    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        return usernameIndex.get(username.trim().toLowerCase());
    }

    public User findById(int id) {
        return graph.hasVertex(id) ? usersById[id] : null;
    }

    /** Username or ID -> User, or null if not found. */
    public User find(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String text = identifier.trim();
        if (text.matches("\\d{1,9}")) {
            return findById(Integer.parseInt(text));
        }
        return findByUsername(text);
    }

    /** Like find(), but throws a clear error when the user does not exist. */
    private User require(String identifier) {
        User user = find(identifier);
        if (user == null) {
            throw new IllegalArgumentException("User '" + identifier + "' not found.");
        }
        return user;
    }

    // ------------------------------------------------------------ 4. Add friend
    public void addFriend(String first, String second) {
        User a = require(first);
        User b = require(second);
        if (a.getId() == b.getId()) {
            throw new IllegalArgumentException("A user cannot add themselves as a friend.");
        }
        if (graph.hasEdge(a.getId(), b.getId())) {
            throw new IllegalArgumentException(
                a.getUsername() + " and " + b.getUsername() + " are already friends.");
        }
        graph.addEdge(a.getId(), b.getId());              // updates both friend lists
    }

    // --------------------------------------------------------- 5. Remove friend
    public void removeFriend(String first, String second) {
        User a = require(first);
        User b = require(second);
        if (a.getId() == b.getId()) {
            throw new IllegalArgumentException("A user cannot remove themselves.");
        }
        if (!graph.removeEdge(a.getId(), b.getId())) {
            throw new IllegalArgumentException(
                a.getUsername() + " and " + b.getUsername() + " are not friends.");
        }
    }

    // ------------------------------------------------------------ 6. Friend list
    public User[] getFriends(String identifier) {
        User user = require(identifier);
        return toUsers(graph.neighbors(user.getId()));
    }

    // ---------------------------------------------------------- 7. Mutual friends
    /** Friends common to both users. O(d1 + d2) using a boolean marker array. */
    public User[] getMutualFriends(String first, String second) {
        User a = require(first);
        User b = require(second);
        if (a.getId() == b.getId()) {
            throw new IllegalArgumentException("Please choose two different users.");
        }
        boolean[] isFriendOfA = new boolean[graph.vertexCount() + 1];
        int[] friendsOfA = graph.neighbors(a.getId());
        for (int i = 0; i < friendsOfA.length; i++) {
            isFriendOfA[friendsOfA[i]] = true;
        }
        int[] friendsOfB = graph.neighbors(b.getId());
        int[] common = new int[friendsOfB.length];
        int count = 0;
        for (int i = 0; i < friendsOfB.length; i++) {
            if (isFriendOfA[friendsOfB[i]]) {
                common[count++] = friendsOfB[i];
            }
        }
        int[] trimmed = new int[count];
        for (int i = 0; i < count; i++) {
            trimmed[i] = common[i];
        }
        return toUsers(trimmed);
    }

    // ------------------------------------------------------------ 8. Shortest path
    /** @return users from first to second, or null if they are not connected. */
    public User[] getShortestPath(String first, String second) {
        User a = require(first);
        User b = require(second);
        int[] path = BFS.shortestPath(graph, a.getId(), b.getId());
        return path == null ? null : toUsers(path);
    }

    // ------------------------------------------------------- 9/10. Display data
    public User[] getAllUsers() {
        User[] all = new User[graph.vertexCount()];
        for (int id = 1; id <= graph.vertexCount(); id++) {
            all[id - 1] = usersById[id];
        }
        return all;
    }

    /** One line per user: "alice -> bob, carol". */
    public String describeNetwork() {
        StringBuilder sb = new StringBuilder();
        for (int id = 1; id <= graph.vertexCount(); id++) {
            sb.append(String.format("%-4d %-12s -> ", id, usersById[id].getUsername()));
            int[] friends = graph.neighbors(id);
            if (friends.length == 0) {
                sb.append("(no friends yet)");
            }
            for (int i = 0; i < friends.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(usersById[friends[i]].getUsername());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public int getUserCount()       { return graph.vertexCount(); }
    public int getFriendshipCount() { return graph.edgeCount(); }

    private User[] toUsers(int[] ids) {
        User[] users = new User[ids.length];
        for (int i = 0; i < ids.length; i++) {
            users[i] = usersById[ids[i]];
        }
        return users;
    }
}
