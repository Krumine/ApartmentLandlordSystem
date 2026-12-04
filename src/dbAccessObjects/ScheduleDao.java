package dbAccessObjects;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Reads the persisted payment schedule (database view over rent_bills).
 * Each row is one monthly due date with its current computed status.
 */
public final class ScheduleDao {

    /** One due date in the tenant's payment calendar. */
    public record Entry(long id, long leaseId, LocalDate periodStart, LocalDate periodEnd,
                        LocalDate dueDate, BigDecimal amountDue, String status) {
        public boolean isPaid() { return "Paid".equals(status) || "Advance-covered".equals(status) || "Settled".equals(status); }
        public boolean isOverdue() { return "Overdue".equals(status); }
    }

    private final Connection connection;

    public ScheduleDao(Connection c) { connection = c; }

    public List<Entry> all() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM payment_schedule ORDER BY due_date,schedule_id", r -> new Entry(
                r.getLong("schedule_id"), r.getLong("lease_id"),
                r.getDate("period_start").toLocalDate(), r.getDate("period_end").toLocalDate(),
                r.getDate("due_date").toLocalDate(), r.getBigDecimal("amount_due"), r.getString("status")));
    }

    public List<Entry> byLease(long leaseId) throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM payment_schedule WHERE lease_id=? ORDER BY due_date,schedule_id", r -> new Entry(
                r.getLong("schedule_id"), r.getLong("lease_id"),
                r.getDate("period_start").toLocalDate(), r.getDate("period_end").toLocalDate(),
                r.getDate("due_date").toLocalDate(), r.getBigDecimal("amount_due"), r.getString("status")), leaseId);
    }
}
