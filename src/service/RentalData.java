package service;

import dbAccessObjects.*;
import dbAccessObjects.PaymentDao.Allocation;
import dbAccessObjects.ScheduleDao.Entry;
import model.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import static model.Validation.ZERO;

/** One consistent database snapshot; never used as permanent storage. */
public final class RentalData {
    private final List<Unit> units;
    private final List<Tenant> tenants;
    private final List<Lease> leases;
    private final List<Bill> bills;
    private final List<Entry> schedule;
    private final List<Payment> payments;
    private final List<Allocation> allocations;
    private final List<DepositSettlement> settlements;

    public RentalData(List<Unit> units, List<Tenant> tenants, List<Lease> leases, List<Bill> bills, List<Entry> schedule,
            List<Payment> payments, List<Allocation> allocations, List<DepositSettlement> settlements) {
        this.units = List.copyOf(units); this.tenants = List.copyOf(tenants); this.leases = List.copyOf(leases);
        this.bills = List.copyOf(bills); this.schedule = List.copyOf(schedule); this.payments = List.copyOf(payments);
        this.allocations = List.copyOf(allocations); this.settlements = List.copyOf(settlements);
    }
    public static RentalData empty() { return new RentalData(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of()); }
    public static RentalData load(Connection c) throws SQLException {
        List<Unit> units = new UnitDao(c).all();
        List<Tenant> tenants = new TenantDao(c).all();
        PaymentDao payments = new PaymentDao(c);
        return new RentalData(units, tenants, new LeaseDao(c).all(tenants, units), new BillDao(c).all(),
                new ScheduleDao(c).all(), payments.all(), payments.allocations(), new SettlementDao(c).all());
    }
    public List<Unit> getUnits() { return units; }
    public List<Tenant> getTenants() { return tenants; }
    public List<Lease> getLeases() { return leases; }
    public List<Bill> getBills() { return bills; }
    public List<Entry> getSchedule() { return schedule; }
    public List<Payment> getPayments() { return payments; }
    public List<DepositSettlement> getSettlements() { return settlements; }
    public Unit unit(long id) { return units.stream().filter(u -> u.getId()==id).findFirst().orElseThrow(() -> missing("Unit")); }
    public Tenant tenant(long id) { return tenants.stream().filter(t -> t.getId()==id).findFirst().orElseThrow(() -> missing("Tenant")); }
    public Lease lease(long id) { return leases.stream().filter(l -> l.getId()==id).findFirst().orElseThrow(() -> missing("Lease")); }
    public Bill bill(long id) { return bills.stream().filter(b -> b.getId()==id).findFirst().orElseThrow(() -> missing("Rental period")); }
    public List<Bill> bills(long lease) { return bills.stream().filter(b -> b.getLeaseId()==lease).toList(); }
    /** Persisted due dates for the tenant's payment calendar. */
    public List<Entry> schedule(long lease) { return schedule.stream().filter(e -> e.leaseId()==lease).toList(); }
    public List<Payment> payments(long lease) { return payments.stream().filter(p -> p.getLeaseId()==lease).toList(); }
    public DepositSettlement settlement(long lease) {
        return settlements.stream().filter(s -> s.getLeaseId()==lease).findFirst().orElse(null);
    }
    public boolean tenantHasHistory(long tenant) {
        return leases.stream().anyMatch(l -> l.getTenant().getId()==tenant);
    }
    public boolean tenantHasActiveLease(long tenant) {
        return leases.stream().anyMatch(l -> l.getTenant().getId()==tenant && l.isActive());
    }

    /** Due now includes overdue balances and bills due today; future rent stays separate. */
    public record AccountBalance(BigDecimal overdue, BigDecimal dueToday, BigDecimal futureRent) {
        public BigDecimal dueNow() { return overdue.add(dueToday); }
    }
    public AccountBalance accountBalance(long lease, LocalDate asOf) {
        BigDecimal overdue = ZERO, dueToday = ZERO, future = ZERO;
        for (Bill bill : bills(lease)) {
            Billing.Balance balance = balance(bill, asOf);
            if (bill.getDueDate().isBefore(asOf)) overdue = overdue.add(balance.total());
            else if (bill.getDueDate().equals(asOf)) dueToday = dueToday.add(balance.total());
            else future = future.add(balance.rentBalance());
        }
        return new AccountBalance(overdue, dueToday, future);
    }
    private static IllegalArgumentException missing(String name) { return new IllegalArgumentException(name + " no longer exists. Refresh and select again."); }

    public Billing.Balance balance(Bill bill, LocalDate asOf) {
        Lease lease = lease(bill.getLeaseId());
        DepositSettlement settlement = settlement(lease.getId());
        if (settlement != null && asOf.isAfter(settlement.getMoveOutDate())) asOf = settlement.getMoveOutDate();
        LocalDate cutoff = asOf;
        List<Billing.Credit> credits = new ArrayList<>();
        BigDecimal feesPaid = ZERO;
        for (Payment payment : payments(lease.getId())) {
            if (payment.getDate().isAfter(cutoff)) continue;
            if (Objects.equals(payment.getBillId(), bill.getId())) {
                if (payment instanceof RentPayment) credits.add(new Billing.Credit(payment.getDate(), payment.getAmount(), false));
                if (payment instanceof LateFeePayment) feesPaid = feesPaid.add(payment.getAmount());
            }
            if (payment instanceof AdvancePayment) {
                for (Allocation a : allocations) if (a.paymentId()==payment.getId() && a.billId()==bill.getId())
                    credits.add(new Billing.Credit(payment.getDate(), a.amount(), true));
            }
        }
        return Billing.balance(bill, lease.getDailyLateFee(), credits, feesPaid, cutoff);
    }

    public BigDecimal deposit(long lease) {
        return payments(lease).stream().filter(p -> p instanceof DepositPayment).map(Payment::getAmount).reduce(ZERO, BigDecimal::add);
    }
    public BigDecimal advanceReceived(long lease) {
        return payments(lease).stream().filter(p -> p instanceof AdvancePayment)
                .map(Payment::getAmount).reduce(ZERO, BigDecimal::add);
    }
    public BigDecimal unusedAdvance(Payment payment) {
        BigDecimal allocated = allocations.stream().filter(a -> a.paymentId()==payment.getId())
                .map(Allocation::amount).reduce(ZERO, BigDecimal::add);
        return payment.getAmount().subtract(allocated);
    }
    public BigDecimal unusedAdvance(long lease) {
        return payments(lease).stream().filter(p -> p instanceof AdvancePayment).map(this::unusedAdvance).reduce(ZERO, BigDecimal::add);
    }

    public DepositSettlement preview(long leaseId, LocalDate moveOut, BigDecimal damages, String description, long approver) {
        Lease lease = lease(leaseId);
        if (!lease.isActive()) throw new IllegalArgumentException("This lease has already ended.");
        if (moveOut == null) throw new IllegalArgumentException("Move-out date is required.");
        // Skip strict check if payments include settlement collections (SETTLE- receipts)
        boolean hasNonSettlePaymentsAfter = payments(leaseId).stream()
            .anyMatch(p -> p.getDate().isAfter(moveOut) && !p.getReceiptNumber().startsWith("SETTLE-"));
        if (hasNonSettlePaymentsAfter)
            throw new IllegalArgumentException("Move-out date cannot precede the latest recorded payment.");
        BigDecimal rent = ZERO, fees = ZERO, credit = unusedAdvance(leaseId);
        for (Bill bill : bills(leaseId)) {
            Billing.Balance balance = balance(bill, moveOut);
            if (bill.getPeriodStart().isAfter(moveOut)) credit = credit.add(balance.rentPaid());
            else { rent = rent.add(balance.rentBalance()); fees = fees.add(balance.feeBalance()); }
        }
        return new DepositSettlement(0, leaseId, moveOut, deposit(leaseId), credit, rent, fees, damages, description, "Pending", approver);
    }
}
