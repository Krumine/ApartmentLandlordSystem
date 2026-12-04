package dbAccessObjects;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class Jdbc {
    @FunctionalInterface 
    interface Mapper<T> { T map(ResultSet result) throws SQLException; }
    private Jdbc() { }
    static void bind(PreparedStatement s, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            Object v = args[i];
            if (v instanceof LocalDate) s.setDate(i + 1, Date.valueOf((LocalDate) v));
            else s.setObject(i + 1, v);
        }
    }
    static <T> List<T> query(Connection c, String sql, Mapper<T> mapper, Object... args) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            bind(s, args);
            try (ResultSet r = s.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (r.next()) rows.add(mapper.map(r));
                return rows;
            }
        }
    }
    static int update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) { bind(s, args); return s.executeUpdate(); }
    }
    static long insert(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(s, args); s.executeUpdate();
            try (ResultSet r = s.getGeneratedKeys()) {
                if (!r.next()) throw new SQLException("No generated ID was returned.");
                return r.getLong(1);
            }
        }
    }
}
