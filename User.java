package model;

/**
 * User is a plain data holder (model class) for one registered person.
 * It does NOT store friends: friendships live in the Graph.
 */
public class User {

    private final int id;            // auto-assigned, never changes
    private final String username;   // stored in lowercase, unique
    private String fullName;
    private String city;
    private String bio;

    public User(int id, String username, String fullName, String city, String bio) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.id = id;
        this.username = username.trim().toLowerCase();
        this.fullName = fullName.trim();
        this.city = (city == null || city.trim().isEmpty()) ? "Not specified" : city.trim();
        this.bio = (bio == null || bio.trim().isEmpty()) ? "No bio yet" : bio.trim();
    }

    // ---------- Getters ----------
    public int getId()          { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getCity()     { return city; }
    public String getBio()      { return bio; }

    // ---------- Setters (only for fields that may change) ----------
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setCity(String city)         { this.city = city; }
    public void setBio(String bio)           { this.bio = bio; }

    /** Multi-line profile used by "Search User" / "View Profile". */
    public String getProfile() {
        return "----------- PROFILE -----------\n"
             + "ID        : " + id + "\n"
             + "Username  : " + username + "\n"
             + "Name      : " + fullName + "\n"
             + "City      : " + city + "\n"
             + "Bio       : " + bio + "\n"
             + "-------------------------------";
    }

    /** One-line form used in lists: "Alice Sharma (@alice, ID 1)". */
    @Override
    public String toString() {
        return fullName + " (@" + username + ", ID " + id + ")";
    }
}
