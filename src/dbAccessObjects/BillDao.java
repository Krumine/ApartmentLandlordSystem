package dbAccessObjects;

import model.Bill;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public final class BillDao {
	
    private final Connection connection;
    public BillDao(Connection c) { connection = c; }
    
    public List<Bill> all() throws SQLException {
    	
        return Jdbc.query(connection, "SELECT * FROM rent_bills ORDER BY period_start,bill_id", r -> new Bill(
                r.getLong("bill_id"), r.getLong("lease_id"), r.getDate("period_start").toLocalDate(),
                r.getDate("period_end").toLocalDate(), r.getDate("due_date").toLocalDate(), r.getBigDecimal("rent_amount")));
    }
    public void insert(Bill b) throws SQLException {
        Jdbc.insert(connection, "INSERT INTO rent_bills(lease_id,period_start,period_end,due_date,rent_amount) VALUES(?,?,?,?,?)",
                b.getLeaseId(), b.getPeriodStart(), b.getPeriodEnd(), b.getDueDate(), b.getRent());
    }
    public void periodEnd(long id, LocalDate end) throws SQLException {
        Jdbc.update(connection, "UPDATE rent_bills SET period_end=? WHERE bill_id=?", end, id);
    }
}