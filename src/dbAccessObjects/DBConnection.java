package dbAccessObjects;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Properties;

/** Connection configuration and atomic transaction boundaries. */
public final class DBConnection {
    @FunctionalInterface public interface Work<T> { T run(Connection connection) throws SQLException; }
    private final String url;
    private final String username;
    private final String password;

    public DBConnection() {
        Properties p = new Properties();
        load(p, "/db.properties");
        load(p, "/db.local.properties");
        url = config("RENTFLOW_DB_URL", p, "db.url", "jdbc:mysql://localhost:3306/rentflow_landlord");
        username = config("RENTFLOW_DB_USER", p, "db.user", "root");
        password = config("RENTFLOW_DB_PASSWORD", p, "db.password", "");
    }

    public DBConnection(String url, String username, String password) {
        this.url = url; this.username = username; this.password = password;
    }

    private static void load(Properties p, String resource) {
        try (InputStream stream = DBConnection.class.getResourceAsStream(resource)) {
            if (stream != null) p.load(new InputStreamReader(stream,StandardCharsets.UTF_8));
        } catch (IOException ex) { throw new DataAccessException("Cannot read database configuration.", ex); }
    }

    private static String config(String env, Properties p, String key, String fallback) {
        String value = System.getenv(env);
        return value == null ? p.getProperty(key, fallback) : value;
    }

    public <T> T read(Work<T> work) { return transact(false, work); }
    public <T> T write(Work<T> work) { return transact(true, work); }

    private <T> T transact(boolean write, Work<T> work) {
        try (Connection c = DriverManager.getConnection(url, username, password)) {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setAutoCommit(false);
            try {
                if (write) {
                    try (PreparedStatement s = c.prepareStatement("SELECT lock_id FROM application_lock WHERE lock_id=1 FOR UPDATE");
                         ResultSet r = s.executeQuery()) {
                        if (!r.next()) throw new SQLException("Missing application lock; import database/apartmentDB.sql.");
                    }
                }
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        } catch (SQLException ex) {
            String message;
            if (ex.getErrorCode() == 1062) message = "That record already exists. Unit numbers, usernames and receipts must be unique.";
            else if (ex.getErrorCode() == 1451) message = "This record has rental history and cannot be deleted.";
            else if (ex.getErrorCode() == 1049 || ex.getErrorCode() == 1146)
                message = "Import database/apartmentDB.sql, then check db.properties.";
            else if (ex.getErrorCode() == 1054 && ex.getMessage()!=null && ex.getMessage().contains("archived"))
                message = "Enable tenant archiving and the payment calendar by importing database/schema_updates.sql into your existing database (or import database/apartmentDB.sql for a fresh setup).";
            else if (ex.getMessage() != null && ex.getMessage().contains("No suitable driver"))
                message = "Add the MySQL Connector/J JAR to your Eclipse build path.";
            else message = "Cannot complete the database operation. Check that MySQL is running and db.properties has the correct connection settings.";
            throw new DataAccessException(message, ex);
        }
    }
}

