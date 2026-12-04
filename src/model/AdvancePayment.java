package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class AdvancePayment extends Payment {
    public AdvancePayment(long id, long lease, Long bill, BigDecimal amount, LocalDate date,
                          String receipt, long receiver, BigDecimal rent, int months) {
        super(id, lease, bill, amount, date, receipt, receiver, rent, months);
        if (bill != null) throw new IllegalArgumentException("Advance payments are allocated separately.");
    }
    @Override public String getType() { return "Advance payment"; }
    @Override public BigDecimal computeAmountDue() { return getBasis().multiply(BigDecimal.valueOf(getUnits())); }
    @Override public String getDescription() { return "Advance rent; allocated to earliest unpaid periods"; }
}

