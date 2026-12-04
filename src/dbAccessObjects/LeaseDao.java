package dbAccessObjects;

import model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class LeaseDao {
    private final Connection connection;
    public LeaseDao(Connection c) { connection = c; }
    public List<Lease> all(List<Tenant> tenants, List<Unit> units) throws SQLException {
        Map<Long,Tenant> tm = tenants.stream().collect(Collectors.toMap(Tenant::getId, Function.identity()));
        Map<Long,Unit> um = units.stream().collect(Collectors.toMap(Unit::getId, Function.identity()));
        return Jdbc.query(connection, "SELECT * FROM leases ORDER BY lease_id DESC", r -> new Lease(
                r.getLong("lease_id"), tm.get(r.getLong("tenant_id")), um.get(r.getLong("unit_id")),
                r.getDate("start_date").toLocalDate(), r.getDate("end_date").toLocalDate(),
                r.getBigDecimal("monthly_rent"), r.getBigDecimal("deposit_required"),
                r.getBigDecimal("advance_required"), r.getBigDecimal("daily_late_fee"), r.getString("status")));
    }
    public long insert(Lease l) throws SQLException {
        return Jdbc.insert(connection, "INSERT INTO leases(tenant_id,unit_id,start_date,end_date,monthly_rent,deposit_required,advance_required,daily_late_fee,status) VALUES(?,?,?,?,?,?,?,?,?)",
                l.getTenant().getId(), l.getUnit().getId(), l.getStartDate(), l.getEndDate(), l.getMonthlyRent(),
                l.getDepositRequired(), l.getAdvanceRequired(), l.getDailyLateFee(), "Active");
    }
    public void extend(long id, LocalDate end) throws SQLException {
        Jdbc.update(connection, "UPDATE leases SET end_date=? WHERE lease_id=?", end, id);
    }
    public void end(long id) throws SQLException { Jdbc.update(connection, "UPDATE leases SET status='Ended' WHERE lease_id=?", id); }
}
