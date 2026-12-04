package service;

import dbAccessObjects.*;
import model.*;
import java.util.Arrays;
import java.util.List;

public final class AuthService {
	
    private final DBConnection database;
    public AuthService(DBConnection database) { this.database = database; }
    public boolean needsSetup() { return database.read(c -> !new UserDao(c).hasUsers()); }

    public User login(String username, char[] password) {
        try {
            String name = Validation.text(username, "Username", 50);
            if (password == null || password.length == 0)
                throw new IllegalArgumentException("Please enter your username and password.");
            UserDao.Credentials credentials = database.read(c -> new UserDao(c).find(name));
            if (credentials == null || !PasswordHasher.verify(password, credentials.passwordHash()))
                throw new IllegalArgumentException("Invalid username or password.");
            return credentials.user();
        } finally { if (password != null) Arrays.fill(password, '\0'); }
    }

    public User createFirstAdmin(String username, char[] password) {
        try {
            String name = username(username);
            String hash = PasswordHasher.hash(password);
            return database.write(c -> {
                UserDao dao = new UserDao(c);
                if (dao.hasUsers()) throw new IllegalArgumentException("Setup is complete. Sign in; only an Admin can add accounts.");
                return new Admin(dao.insert(name, hash, "Admin"), name);
            });
        } finally { if (password != null) Arrays.fill(password, '\0'); }
    }

    public void createUser(User actor, String username, char[] password, String role) {
        try {
            requireAdmin(actor);
            String name = username(username);
            if (!"Admin".equals(role) && !"Staff".equals(role)) throw new IllegalArgumentException("Choose a valid role.");
            String hash = PasswordHasher.hash(password);
            database.write(c -> { new UserDao(c).insert(name, hash, role); return null; });
        } finally { if (password != null) Arrays.fill(password, '\0'); }
    }

    public List<User> users(User actor) {
        requireAdmin(actor);
        return database.read(c -> new UserDao(c).all());
    }
    private static String username(String value) {
        String name = Validation.text(value, "Username", 50);
        if (!name.matches("[A-Za-z0-9._-]{3,50}"))
            throw new IllegalArgumentException("Username needs 3 to 50 letters, numbers, dots, underscores or hyphens.");
        return name;
    }
    private static void requireAdmin(User actor) {
        if (actor == null || !actor.can(Permission.USERS)) throw new SecurityException("Only an Admin can manage accounts.");
    }
}
