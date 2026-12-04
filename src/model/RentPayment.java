package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class RentPayment extends Payment {
    public RentPayment(long id, long lease, Long bill, BigDecimal amount, LocalDate date,
                       String receipt, long receiver, BigDecimal rent, int ignored) {
        super(id, lease, bill, amount, date, receipt, receiver, rent, 1);
        if (bill == null) throw new IllegalArgumentException("Rent must reference a rental period.");
    }
    @Override public String getType() { return "Rent"; }
    @Override public BigDecimal computeAmountDue() { return getBasis(); }
    @Override public String getDescription() { return "Monthly rent for bill #" + getBillId(); }
}
