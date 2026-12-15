import model.User;
import service.SocialNetwork;

import java.util.Scanner;

/**
 * Main: console menu (UI layer only). It reads input, calls SocialNetwork,
 * and prints results. All rules and logic live in the other classes.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final SocialNetwork network = new SocialNetwork();

    public static void main(String[] args) {
        System.out.println("Welcome to the Mini Social Network!");
        if (askYesNo("Load sample users and friendships for a quick demo?")) {
            loadSampleData();
            System.out.println("Sample data loaded: " + network.getUserCount() + " users, "
                    + network.getFriendshipCount() + " friendships.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) {    // input ended (Ctrl+D / piped input)
                break;
            }
            String choice = readLine("Choose an option: ");
            System.out.println();
            try {
                switch (choice.trim()) {
                    case "1":  registerUser();        break;
                    case "2":  searchUser();          break;
                    case "3":  addFriend();           break;
                    case "4":  removeFriend();        break;
                    case "5":  viewFriends();         break;
                    case "6":  viewMutualFriends();   break;
                    case "7":  findShortestPath();    break;
                    case "8":  displayAllUsers();     break;
                    case "9":  displayNetwork();      break;
                    case "10": running = false;       break;
                    default:   System.out.println("Please enter a number from 1 to 10.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    // ------------------------------------------------------------------ menu
    private static void printMenu() {
        System.out.println();
        System.out.println("========== MINI SOCIAL NETWORK ==========");
        System.out.println();
        System.out.println("1. Register User");
        System.out.println("2. Search User");
        System.out.println("3. Add Friend");
        System.out.println("4. Remove Friend");
        System.out.println("5. View Friends");
        System.out.println("6. View Mutual Friends");
        System.out.println("7. Find Shortest Connection");
        System.out.println("8. Display All Users");
        System.out.println("9. Display Network");
        System.out.println("10. Exit");
        System.out.println();
    }

    // -------------------------------------------------------------- features
    private static void registerUser() {
        String username = readLine("Username (3-20 chars, letters/digits/_): ");
        String fullName = readLine("Full name: ");
        String city = readLine("City (optional): ");
        String bio = readLine("Bio (optional): ");
        User user = network.registerUser(username, fullName, city, bio);
        System.out.println("Registered successfully!");
        System.out.println(user.getProfile());
    }

    private static void searchUser() {
        String id = readLine("Enter username or ID: ");
        User user = network.find(id);
        if (user == null) {
            System.out.println("No user found for '" + id.trim() + "'.");
        } else {
            System.out.println(user.getProfile());
        }
    }

    private static void addFriend() {
        String a = readLine("Your username or ID: ");
        String b = readLine("Friend's username or ID: ");
        network.addFriend(a, b);
        System.out.println(network.find(a) + " and " + network.find(b) + " are now friends.");
    }

    private static void removeFriend() {
        String a = readLine("Your username or ID: ");
        String b = readLine("Friend to remove (username or ID): ");
        network.removeFriend(a, b);
        System.out.println("Friendship removed between " + network.find(a).getUsername()
                + " and " + network.find(b).getUsername() + ".");
    }

    private static void viewFriends() {
        String id = readLine("Enter username or ID: ");
        User user = network.find(id);
        User[] friends = network.getFriends(id);
        System.out.println("Friends of " + user + ": " + friends.length);
        if (friends.length == 0) {
            System.out.println("  (no friends yet)");
        }
        for (int i = 0; i < friends.length; i++) {
            System.out.println("  " + (i + 1) + ". " + friends[i]);
        }
    }

    private static void viewMutualFriends() {
        String a = readLine("First username or ID: ");
        String b = readLine("Second username or ID: ");
        User[] mutual = network.getMutualFriends(a, b);
        System.out.println("Mutual friends of " + network.find(a).getUsername() + " and "
                + network.find(b).getUsername() + ": " + mutual.length);
        if (mutual.length == 0) {
            System.out.println("  (none)");
        }
        for (int i = 0; i < mutual.length; i++) {
            System.out.println("  " + (i + 1) + ". " + mutual[i]);
        }
    }

    private static void findShortestPath() {
        String a = readLine("From (username or ID): ");
        String b = readLine("To (username or ID): ");
        User[] path = network.getShortestPath(a, b);
        if (path == null) {
            System.out.println("No connection found between " + network.find(a).getUsername()
                    + " and " + network.find(b).getUsername() + ".");
            return;
        }
        if (path.length == 1) {
            System.out.println("Both are the same user.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.length; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(path[i].getUsername());
        }
        System.out.println("Shortest connection: " + sb);
        System.out.println("Degrees of separation: " + (path.length - 1));
        if (path.length == 2) {
            System.out.println("They are direct friends.");
        } else if (path.length == 3) {
            System.out.println("Connected through mutual friend: " + path[1]);
        } else {
            System.out.print("Connected through: ");
            for (int i = 1; i < path.length - 1; i++) {
                System.out.print((i > 1 ? ", " : "") + path[i].getUsername());
            }
            System.out.println();
        }
    }

    private static void displayAllUsers() {
        User[] all = network.getAllUsers();
        System.out.println("Registered users: " + all.length);
        if (all.length == 0) {
            System.out.println("  (no users yet)");
        }
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + all[i] + " - " + all[i].getCity());
        }
    }

    private static void displayNetwork() {
        System.out.println("Users: " + network.getUserCount()
                + " | Friendships: " + network.getFriendshipCount());
        System.out.println("ID   User         -> Friends");
        System.out.println("-------------------------------------------");
        if (network.getUserCount() == 0) {
            System.out.println("(network is empty)");
        } else {
            System.out.print(network.describeNetwork());
        }
    }

    // --------------------------------------------------------------- helpers
    private static void loadSampleData() {
        network.registerUser("alice", "Alice Sharma", "Delhi", "Loves coding");
        network.registerUser("bob", "Bob Verma", "Mumbai", "Cricket fan");
        network.registerUser("carol", "Carol Singh", "Pune", "Photographer");
        network.registerUser("dina", "Dina Patel", "Delhi", "Bookworm");
        network.registerUser("eshan", "Eshan Rao", "Chennai", "Gamer");
        network.registerUser("farah", "Farah Khan", "Jaipur", "Traveller");
        network.registerUser("gopal", "Gopal Nair", "Kochi", "Musician");
        network.addFriend("alice", "bob");
        network.addFriend("alice", "carol");
        network.addFriend("bob", "dina");
        network.addFriend("carol", "dina");
        network.addFriend("dina", "eshan");
        network.addFriend("farah", "gopal");   // a separate group: not connected to the rest
    }

    /** Prints a prompt and returns the typed line ("" if input has ended). */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine();
    }

    private static boolean askYesNo(String question) {
        String answer = readLine(question + " (y/n): ");
        return answer.trim().equalsIgnoreCase("y");
    }
}
