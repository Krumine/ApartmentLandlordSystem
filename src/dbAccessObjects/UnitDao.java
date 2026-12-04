package dbAccessObjects;

import model.Unit;
import java.sql.*;
import java.util.List;

public final class UnitDao {
    private final Connection connection;
    
    
    public UnitDao(Connection c) {
    	connection = c; 
    
    }
    
    public List<Unit> all() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM units ORDER BY unit_number", r -> new Unit(
                r.getLong("unit_id"), r.getString("unit_number"), r.getString("description"),
                r.getBigDecimal("monthly_rate"), r.getString("status")));
    }
    
    public long save(Unit u) throws SQLException {
        if (u.getId() == 0) return Jdbc.insert(connection,
                "INSERT INTO units(unit_number,description,monthly_rate,status) VALUES(?,?,?,?)",
                u.getNumber(), u.getDescription(), u.getMonthlyRate(), u.getStatus());
        Jdbc.update(connection, "UPDATE units SET unit_number=?,description=?,monthly_rate=?,status=? WHERE unit_id=?",
                u.getNumber(), u.getDescription(), u.getMonthlyRate(), u.getStatus(), u.getId());
        return u.getId();
    }
    
    public void status(long id, String status) throws SQLException {
        Jdbc.update(connection, "UPDATE units SET status=? WHERE unit_id=?", status, id);
    }
    public void delete(long id) throws SQLException { Jdbc.update(connection, "DELETE FROM units WHERE unit_id=?", id); }
}
