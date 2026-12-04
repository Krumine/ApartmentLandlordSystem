package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** A receipt is immutable after it has been recorded. */
public abstract class Payment {
    private final long id;
    private final long leaseId;
    private final Long billId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String receiptNumber;
    private final long receivedBy;
    private final BigDecimal basis;
    private final int units;

    protected Payment(long id, long leaseId, Long billId, BigDecimal amount, LocalDate date,
                      String receipt, long receivedBy, BigDecimal basis, int units) {
        this.id = id;
        this.leaseId = leaseId;
        this.billId = billId;
        this.amount = Validation.money(amount, "Payment amount", true);
        this.date = Objects.requireNonNull(date, "Payment date is required.");
        this.receiptNumber = Validation.text(receipt, "Receipt number", 60);
        this.receivedBy = receivedBy;
        this.basis = Validation.money(basis, "Payment basis", false);
        if (units < 0) throw new IllegalArgumentException("Payment units cannot be negative.");
        this.units = units;
    }

    public final long getId() { return id; }
    public final long getLeaseId() { return leaseId; }
    public final Long getBillId() { return billId; }
    public final BigDecimal getAmount() { return amount; }
    public final LocalDate getDate() { return date; }
    public final String getReceiptNumber() { return receiptNumber; }
    public final long getReceivedBy() { return receivedBy; }
    public final BigDecimal getBasis() { return basis; }
    public final int getUnits() { return units; }
    public abstract String getType();
    
    public abstract BigDecimal computeAmountDue();
    
    public abstract String getDescription();
}
