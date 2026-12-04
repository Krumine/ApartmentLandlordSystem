package dbAccessObjects;

import model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public final class PaymentDao {
    public record Allocation(long paymentId, long billId, BigDecimal amount) { }
    private final Connection connection;
    public PaymentDao(Connection c) { connection = c; }
    public static Payment payment(String type, long id, long lease, Long bill, BigDecimal amount,
            LocalDate date, String receipt, long receiver, BigDecimal basis, int units) {
        return switch (type) {
            case "Rent" -> new RentPayment(id, lease, bill, amount, date, receipt, receiver, basis, units);
            case "Advance payment" -> new AdvancePayment(id, lease, bill, amount, date, receipt, receiver, basis, units);
            case "Security deposit" -> new DepositPayment(id, lease, bill, amount, date, receipt, receiver, basis, units);
            case "Late fee" -> new LateFeePayment(id, lease, bill, amount, date, receipt, receiver, basis, units);
            default -> throw new IllegalArgumentException("Choose a valid payment type.");
        };
    }
    public List<Payment> all() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM payments ORDER BY payment_date,payment_id", r -> payment(
                r.getString("payment_type"), r.getLong("payment_id"), r.getLong("lease_id"),
                r.getObject("bill_id") == null ? null : r.getLong("bill_id"), r.getBigDecimal("amount"),
                r.getDate("payment_date").toLocalDate(), r.getString("receipt_number"), r.getLong("received_by"),
                r.getBigDecimal("calculation_basis"), r.getInt("calculation_units")));
    }
    public List<Allocation> allocations() throws SQLException {
        return Jdbc.query(connection, "SELECT * FROM advance_allocations", r -> new Allocation(
                r.getLong("payment_id"), r.getLong("bill_id"), r.getBigDecimal("amount")));
    }
    public long insert(Payment p) throws SQLException {
        return Jdbc.insert(connection, "INSERT INTO payments(lease_id,bill_id,payment_type,amount,payment_date,receipt_number,received_by,calculation_basis,calculation_units) VALUES(?,?,?,?,?,?,?,?,?)",
                p.getLeaseId(), p.getBillId(), p.getType(), p.getAmount(), p.getDate(), p.getReceiptNumber(),
                p.getReceivedBy(), p.getBasis(), p.getUnits());
    }
    public void allocate(long payment, long bill, BigDecimal amount) throws SQLException {
        Jdbc.update(connection, "INSERT INTO advance_allocations(payment_id,bill_id,amount) VALUES(?,?,?) ON DUPLICATE KEY UPDATE amount=amount+?",
                payment, bill, amount, amount);
    }
}
