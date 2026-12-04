package dbAccessObjects;

import model.Tenant;
import java.sql.*;
import java.util.List;

public final class TenantDao {
    private final Connection connection;
    public TenantDao(Connection c) { connection = c; }
    public List<Tenant> all() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM tenants ORDER BY full_name,tenant_id", r -> new Tenant(
                r.getLong("tenant_id"), r.getString("full_name"), r.getString("contact_number"),
                r.getString("identification_number"), r.getString("emergency_contact"), r.getString("emergency_contact_number"), r.getBoolean("archived")));
    }
    public long save(Tenant t) throws SQLException {
        if (t.getId() == 0) return Jdbc.insert(connection,
                "INSERT INTO tenants(full_name,contact_number,identification_number,emergency_contact,emergency_contact_number) VALUES(?,?,?,?,?)",
                t.getFullName(), t.getContactNumber(), t.getIdentificationNumber(), t.getEmergencyContact(), t.getEmergencyContactNumber());
        Jdbc.update(connection, "UPDATE tenants SET full_name=?,contact_number=?,identification_number=?,emergency_contact=?,emergency_contact_number=? WHERE tenant_id=?",
                t.getFullName(), t.getContactNumber(), t.getIdentificationNumber(), t.getEmergencyContact(), t.getEmergencyContactNumber(), t.getId());
        return t.getId();
    }
    public void delete(long id) throws SQLException { Jdbc.update(connection, "DELETE FROM tenants WHERE tenant_id=?", id); }
    public void setArchived(long id, boolean archived) throws SQLException {
        Jdbc.update(connection, "UPDATE tenants SET archived=? WHERE tenant_id=?", archived, id);
    }
}
