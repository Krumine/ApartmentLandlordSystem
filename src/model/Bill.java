package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** An immutable scheduled rental period. Balances are computed from receipts. */
public final class Bill {
    private final long id;
    private final long leaseId;
    private final LocalDate periodStart;
    private final LocalDate periodEnd;
    private final LocalDate dueDate;
    private final BigDecimal rent;

    public Bill(long id, long leaseId, LocalDate start, LocalDate end, LocalDate due, BigDecimal rent) {
        if (start == null || end == null || due == null || end.isBefore(start))
            throw new IllegalArgumentException("Invalid billing dates.");
        this.id = id;
        this.leaseId = leaseId;
        this.periodStart = start;
        this.periodEnd = end;
        this.dueDate = due;
        this.rent = Validation.money(rent, "Scheduled rent", true);
    }

    public long getId() { return id; }
    public long getLeaseId() { return leaseId; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getRent() { return rent; }
}
