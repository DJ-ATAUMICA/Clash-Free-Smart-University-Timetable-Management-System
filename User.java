package clashfree.model;

public abstract class User {
    private String username;
    private String password;

    public User(String username, String password) {
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("Username is required");
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters");
        this.username = username.trim();
        this.password = password;
    }

    public String getUsername() { return username; }
    public boolean passwordMatches(String p) { return password.equals(p); }
    public String getPassword() { return password; }

    public abstract String getRole();
    public abstract boolean canModifyData();
}
