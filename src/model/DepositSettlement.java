package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import static model.Validation.ZERO;

public final class DepositSettlement {
    private final long id;
    private final long leaseId;
    private final LocalDate moveOutDate;
    private final BigDecimal depositHeld;
    private final BigDecimal advanceCredit;
    private final BigDecimal unpaidRent;
    private final BigDecimal lateFees;
    private final BigDecimal damages;
    private final String damageDescription;
    private final String refundStatus;
    private final long approvedBy;

    public DepositSettlement(long id, long lease, LocalDate moveOut, BigDecimal deposit,
            BigDecimal advance, BigDecimal rent, BigDecimal fees, BigDecimal damages,
            String description, String refundStatus, long approvedBy) {
        this.id = id;
        this.leaseId = lease;
        this.moveOutDate = java.util.Objects.requireNonNull(moveOut);
        this.depositHeld = Validation.money(deposit, "Deposit held", false);
        this.advanceCredit = Validation.money(advance, "Advance credit", false);
        this.unpaidRent = Validation.money(rent, "Unpaid rent", false);
        this.lateFees = Validation.money(fees, "Late fees", false);
        this.damages = Validation.money(damages, "Damage charge", false);
        this.damageDescription = damages.signum() > 0
                ? Validation.text(description, "Damage description", 500)
                : Validation.optional(description, "Damage description", 500);
        if (!"Pending".equals(refundStatus) && !"Paid".equals(refundStatus))
            throw new IllegalArgumentException("Invalid refund status.");
        this.refundStatus = refundStatus;
        this.approvedBy = approvedBy;
    }

    public long getId() { return id; }
    public long getLeaseId() { return leaseId; }
    public LocalDate getMoveOutDate() { return moveOutDate; }
    public BigDecimal getDepositHeld() { return depositHeld; }
    public BigDecimal getAdvanceCredit() { return advanceCredit; }
    public BigDecimal getUnpaidRent() { return unpaidRent; }
    public BigDecimal getLateFees() { return lateFees; }
    public BigDecimal getDamages() { return damages; }
    public String getDamageDescription() { return damageDescription; }
    public String getRefundStatus() { return refundStatus; }
    public long getApprovedBy() { return approvedBy; }
    public BigDecimal getDeductions() { return unpaidRent.add(lateFees).add(damages); }
    public BigDecimal getRefund() { return depositHeld.add(advanceCredit).subtract(getDeductions()).max(ZERO); }
    public BigDecimal getAmountOwed() { return getDeductions().subtract(depositHeld).subtract(advanceCredit).max(ZERO); }
}
