package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class LateFeePayment extends Payment {
    public LateFeePayment(long id, long lease, Long bill, BigDecimal amount, LocalDate date,
                          String receipt, long receiver, BigDecimal dailyFee, int days) {
        super(id, lease, bill, amount, date, receipt, receiver, dailyFee, days);
        if (bill == null) throw new IllegalArgumentException("A late fee must reference a rental period.");
    }
    @Override public String getType() { return "Late fee"; }
    @Override public BigDecimal computeAmountDue() { return getBasis().multiply(BigDecimal.valueOf(getUnits())); }
    @Override public String getDescription() { return "Late fee for " + getUnits() + " overdue day(s)"; }
}
