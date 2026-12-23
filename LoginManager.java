package clashfree.logic;

import clashfree.model.User;
import java.util.List;

public class LoginManager {
    public static final int MAX_ATTEMPTS = 3;

    private List<User> users;
    private int failedAttempts = 0;

    public LoginManager(List<User> users) { this.users = users; }

    public boolean isBlocked() { return failedAttempts >= MAX_ATTEMPTS; }
    public int attemptsLeft() { return MAX_ATTEMPTS - failedAttempts; }

    public User login(String username, String password) {
        if (isBlocked()) throw new IllegalStateException("Login is blocked after " + MAX_ATTEMPTS + " wrong attempts. Restart the program.");
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            throw new IllegalArgumentException("Enter both username and password");
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.passwordMatches(password)) {
                failedAttempts = 0;
                return u;
            }
        }
        failedAttempts++;
        if (isBlocked()) throw new IllegalStateException("Wrong username or password. Login is now blocked.");
        throw new IllegalArgumentException("Wrong username or password. " + attemptsLeft() + " attempt(s) left.");
    }
}
