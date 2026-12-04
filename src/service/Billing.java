package service;

import model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static model.Validation.ZERO;

/** Pure calculations, shared by payment validation, dashboards and reports. */
public final class Billing {
    public record Credit(LocalDate date, BigDecimal amount, boolean advance) { }
    public record Balance(BigDecimal rentPaid, BigDecimal advancePaid, BigDecimal rentBalance,
            BigDecimal lateFee, BigDecimal feePaid, BigDecimal feeBalance, int daysOverdue, String status) {
        public BigDecimal total() { return rentBalance.add(feeBalance); }
    }
    private Billing() { }

    /** Anchor every period to the original start day (Jan 31 -> Feb 28 -> Mar 31). */
    public static List<Bill> schedule(Lease lease) {
        List<Bill> bills = new ArrayList<>();
        for (int month = 0; !lease.getStartDate().plusMonths(month).isAfter(lease.getEndDate()); month++) {
            LocalDate start = lease.getStartDate().plusMonths(month);
            LocalDate end = lease.getStartDate().plusMonths(month + 1).minusDays(1);
            if (end.isAfter(lease.getEndDate())) end = lease.getEndDate();
            bills.add(new Bill(0, lease.getId(), start, end, start, lease.getMonthlyRent()));
        }
        return List.copyOf(bills);
    }

    public static Balance balance(Bill bill, BigDecimal dailyFee, List<Credit> credits,
                                  BigDecimal feePaid, LocalDate asOf) {
        List<Credit> effective = credits.stream().filter(p -> !p.date().isAfter(asOf))
                .sorted(Comparator.comparing(Credit::date)).toList();
        BigDecimal paid = ZERO;
        BigDecimal advanced = ZERO;
        LocalDate stop = asOf;
        boolean covered = false;
        for (Credit credit : effective) {
            paid = paid.add(credit.amount());
            if (credit.advance()) advanced = advanced.add(credit.amount());
            if (!covered && paid.compareTo(bill.getRent()) >= 0) {
                stop = credit.date();
                covered = true;
            }
        }
        int days = (int) Math.max(0, ChronoUnit.DAYS.between(bill.getDueDate(), stop));
        BigDecimal fee = dailyFee.multiply(BigDecimal.valueOf(days));
        BigDecimal rentBalance = bill.getRent().subtract(paid).max(ZERO);
        BigDecimal feeBalance = fee.subtract(feePaid).max(ZERO);
        String status;
        if (rentBalance.add(feeBalance).signum() == 0) status = advanced.signum() > 0 ? "Advance-covered" : "Paid";
        else if (bill.getDueDate().isBefore(asOf)) status = "Overdue";
        else if (paid.add(feePaid).signum() > 0) status = "Partial";
        else status = "Upcoming";
        return new Balance(paid, advanced, rentBalance, fee, feePaid, feeBalance, days, status);
    }
}
