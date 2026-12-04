package dbAccessObjects;

import model.*;
import java.sql.*;
import java.util.List;

public final class UserDao {
    public record Credentials(User user, String passwordHash) { }
    private final Connection connection;
    public UserDao(Connection c) { connection = c; }
    
    private static User user(ResultSet r) throws SQLException {
        return "Admin".equals(r.getString("role"))
                ? new Admin(r.getLong("user_id"), r.getString("username"))
                : new Staff(r.getLong("user_id"), r.getString("username"));
    }
    
    public boolean hasUsers() throws SQLException {
        return !Jdbc.query(connection, "SELECT user_id FROM users LIMIT 1", r -> r.getLong(1)).isEmpty();
    }
    
    public Credentials find(String username) throws SQLException {
        List<Credentials> rows = Jdbc.query(connection, "SELECT * FROM users WHERE username=?", r ->
                new Credentials(user(r), r.getString("password_hash")), username);
        return rows.isEmpty() ? null : rows.get(0);
    }
    
    public List<User> all() throws SQLException {
        return Jdbc.query(connection, "SELECT user_id,username,role FROM users ORDER BY username", UserDao::user);
    }
    
    public long insert(String username, String hash, String role) throws SQLException {
        return Jdbc.insert(connection, "INSERT INTO users(username,password_hash,role) VALUES(?,?,?)", username, hash, role);
    }
}
