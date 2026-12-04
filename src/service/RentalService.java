package service;

import dbAccessObjects.*;
import model.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import static model.Validation.ZERO;

/** All mutations validate permissions and reload current state inside a transaction. */
public final class RentalService {
    private final DBConnection database;
    private final User user;
    private final Clock clock;
    public RentalService(DBConnection database, User user) { this(database, user, Clock.systemDefaultZone()); }
    public RentalService(DBConnection database, User user, Clock clock) {
        this.database = Objects.requireNonNull(database); this.user = Objects.requireNonNull(user); this.clock = clock;
    }
    public User getUser() { return user; }
    public LocalDate today() { return LocalDate.now(clock); }
    public RentalData load() { return database.read(RentalData::load); }
    private void require(Permission permission) {
        if (!user.can(permission)) throw new SecurityException("Your role does not permit this action.");
    }

    public long saveUnit(Unit unit) {
        require(Permission.UNITS);
        return database.write(c -> {
            RentalData data = RentalData.load(c);
            if (unit.getId()!=0) data.unit(unit.getId());
            boolean active = data.getLeases().stream().anyMatch(l -> l.isActive() && l.getUnit().getId()==unit.getId());
            if (active && !"Occupied".equals(unit.getStatus())) throw new IllegalArgumentException("Settle the active lease before releasing this unit.");
            if (!active && "Occupied".equals(unit.getStatus())) throw new IllegalArgumentException("Create a lease to mark a unit occupied.");
            return new UnitDao(c).save(unit);
        });
    }
    public void deleteUnit(long id) {
        require(Permission.UNITS);
        database.write(c -> {
            RentalData data = RentalData.load(c); data.unit(id);
            if (data.getLeases().stream().anyMatch(l -> l.getUnit().getId()==id))
                throw new IllegalArgumentException("This unit has lease history and cannot be deleted. Use Under repair when unavailable.");
            new UnitDao(c).delete(id); return null;
        });
    }
    public long saveTenant(Tenant tenant) {
        require(Permission.TENANTS);
        return database.write(c -> {
            if (tenant.getId()!=0) RentalData.load(c).tenant(tenant.getId());
            return new TenantDao(c).save(tenant);
        });
    }
    public void deleteTenant(long id) {
        require(Permission.TENANTS);
        database.write(c -> {
            RentalData data = RentalData.load(c); data.tenant(id);
            if (data.tenantHasHistory(id))
                throw new IllegalArgumentException("This tenant has lease history. After closing active leases, use Archive tenant to keep that history.");
            new TenantDao(c).delete(id); return null;
        });
    }

    public void setTenantArchived(long id, boolean archived) {
        require(Permission.TENANTS);
        database.write(c -> {
            RentalData data = RentalData.load(c); data.tenant(id);
            if (archived && data.tenantHasActiveLease(id))
                throw new IllegalArgumentException("Close this tenant's active leases before archiving.");
            new TenantDao(c).setArchived(id, archived); return null;
        });
    }

    public long createLease(long tenant, long unit, LocalDate start, LocalDate end, BigDecimal rent,
            BigDecimal deposit, BigDecimal advance, BigDecimal dailyFee) {
        require(Permission.LEASES);
        return database.write(c -> {
            RentalData data = RentalData.load(c);
            Unit selected = data.unit(unit);
            if (data.tenant(tenant).isArchived()) throw new IllegalArgumentException("Restore the archived tenant before creating a lease.");
            if (!"Vacant".equals(selected.getStatus())) throw new IllegalArgumentException("Select a vacant unit.");
            if (data.getLeases().stream().anyMatch(l -> l.isActive() && l.getUnit().getId()==unit))
                throw new IllegalArgumentException("This unit already has an active lease.");
            Lease lease = new Lease(0, data.tenant(tenant), selected, start, end, rent, deposit, advance, dailyFee, "Active");
            long id = new LeaseDao(c).insert(lease);
            Lease saved = new Lease(id, lease.getTenant(), selected, start, end, rent, deposit, advance, dailyFee, "Active");
            for (Bill bill : Billing.schedule(saved)) new BillDao(c).insert(bill);
            new UnitDao(c).status(unit, "Occupied"); return id;
        });
    }

    public void extendLease(long id, LocalDate end) {
        require(Permission.LEASES);
        database.write(c -> {
            RentalData data = RentalData.load(c); Lease old = active(data, id);
            if (end == null || !end.isAfter(old.getEndDate())) throw new IllegalArgumentException("The new end date must be after the current end date.");
            Lease renewed = new Lease(id, old.getTenant(), old.getUnit(), old.getStartDate(), end,
                    old.getMonthlyRent(), old.getDepositRequired(), old.getAdvanceRequired(), old.getDailyLateFee(), "Active");
            new LeaseDao(c).extend(id, end);
            Map<LocalDate,Bill> existing = new HashMap<>();
            for (Bill b : data.bills(id)) existing.put(b.getPeriodStart(), b);
            BillDao bills = new BillDao(c);
            for (Bill b : Billing.schedule(renewed)) {
                if (existing.containsKey(b.getPeriodStart())) bills.periodEnd(existing.get(b.getPeriodStart()).getId(), b.getPeriodEnd());
                else bills.insert(b);
            }
            allocateAdvances(c, id); return null;
        });
    }

    public Payment recordPayment(long leaseId, Long billId, String type, BigDecimal amount, LocalDate date) {
        require(Permission.PAYMENTS);
        Validation.money(amount, "Payment amount", true);
        if (date == null || date.isAfter(today())) throw new IllegalArgumentException("Payment date must be today or earlier.");
        return database.write(c -> {
            RentalData data = RentalData.load(c); Lease lease = active(data, leaseId);
            if (data.payments(leaseId).stream().anyMatch(p -> p.getDate().isAfter(date)))
                throw new IllegalArgumentException("Record payments in date order. Date cannot precede the latest receipt for this lease.");
            BigDecimal basis, limit;
            int units = 1;
            Long effectiveBill = null;
            if ("Rent".equals(type) || "Late fee".equals(type)) {
                if (billId == null) throw new IllegalArgumentException("Select a rental period.");
                Bill bill = data.bill(billId);
                if (bill.getLeaseId()!=leaseId) throw new IllegalArgumentException("The selected period belongs to another lease.");
                if (date.isBefore(bill.getPeriodStart())) throw new IllegalArgumentException("Use Advance payment for a future rental period.");
                Billing.Balance balance = data.balance(bill, date);
                effectiveBill = billId;
                if ("Rent".equals(type)) { basis = bill.getRent(); limit = balance.rentBalance(); }
                else { basis = lease.getDailyLateFee(); units = balance.daysOverdue(); limit = balance.feeBalance(); }
            } else if ("Security deposit".equals(type)) {
                basis = lease.getDepositRequired(); limit = basis.subtract(data.deposit(leaseId));
            } else if ("Advance payment".equals(type)) {
                basis = lease.getMonthlyRent();
                try { units = amount.divide(basis, 0, java.math.RoundingMode.CEILING).intValueExact(); }
                catch (ArithmeticException ex) { throw new IllegalArgumentException("The advance amount is too large for this monthly rent."); }
                limit = amount; // Excess is retained as unused credit, then reused on renewal or refunded.
            } else throw new IllegalArgumentException("Choose a valid payment type.");
            String receipt = "RF-" + date.toString().replace("-", "") + "-" + UUID.randomUUID();
            Payment payment = PaymentDao.payment(type, 0, leaseId, effectiveBill, amount, date, receipt, user.getId(), basis, units);
            // The same call uses the calculation defined by the concrete subclass.
            BigDecimal contractualAmount = payment.computeAmountDue();
            if (payment instanceof RentPayment) limit = contractualAmount.subtract(data.balance(data.bill(billId),date).rentPaid());
            if (payment instanceof LateFeePayment) limit = contractualAmount.subtract(data.balance(data.bill(billId),date).feePaid());
            if (payment instanceof DepositPayment) limit = contractualAmount.subtract(data.deposit(leaseId));
            if (amount.compareTo(limit)>0) throw new IllegalArgumentException("Payment exceeds the remaining " + type.toLowerCase() + " balance (PHP " + limit + ").");
            long id = new PaymentDao(c).insert(payment);
            if (payment instanceof AdvancePayment) allocateAdvances(c, leaseId);
            return PaymentDao.payment(type, id, leaseId, effectiveBill, amount, date, receipt, user.getId(), basis, units);
        });
    }

    private static void allocateAdvances(Connection c, long leaseId) throws SQLException {
        RentalData data = RentalData.load(c);
        PaymentDao dao = new PaymentDao(c);
        Map<Long,BigDecimal> remaining = new LinkedHashMap<>();
        LocalDate asOf = data.payments(leaseId).stream().map(Payment::getDate).max(LocalDate::compareTo).orElse(LocalDate.MIN);
        for (Bill bill : data.bills(leaseId)) remaining.put(bill.getId(), data.balance(bill, asOf).rentBalance());
        for (Payment payment : data.payments(leaseId)) {
            if (!(payment instanceof AdvancePayment)) continue;
            BigDecimal credit = data.unusedAdvance(payment);
            for (Bill bill : data.bills(leaseId)) {
                BigDecimal allocation = credit.min(remaining.get(bill.getId()));
                if (allocation.signum() > 0) {
                    dao.allocate(payment.getId(), bill.getId(), allocation);
                    remaining.put(bill.getId(), remaining.get(bill.getId()).subtract(allocation));
                    credit = credit.subtract(allocation);
                }
            }
        }
    }

    public DepositSettlement saveSettlement(long lease, LocalDate moveOut, BigDecimal damages, String description) {
        return saveSettlement(lease, moveOut, damages, description, null);
    }
    public DepositSettlement saveSettlement(DepositSettlement preview) {
        return saveSettlement(preview.getLeaseId(), preview.getMoveOutDate(), preview.getDamages(), preview.getDamageDescription(), preview);
    }
    private DepositSettlement saveSettlement(long lease, LocalDate moveOut, BigDecimal damages, String description, DepositSettlement expected) {
        require(Permission.SETTLEMENTS);
        if (moveOut == null || moveOut.isAfter(today())) throw new IllegalArgumentException("Move-out date must be today or earlier.");
        return database.write(c -> {
            RentalData data = RentalData.load(c); Lease active = active(data, lease);
            if (data.settlement(lease) != null)
                throw new IllegalArgumentException("A settlement for this lease already exists. Select it from the table below.");
            DepositSettlement snapshot = data.preview(lease, moveOut, damages, description, user.getId());
            if (expected != null && (snapshot.getDepositHeld().compareTo(expected.getDepositHeld())!=0
                    || snapshot.getAdvanceCredit().compareTo(expected.getAdvanceCredit())!=0
                    || snapshot.getUnpaidRent().compareTo(expected.getUnpaidRent())!=0
                    || snapshot.getLateFees().compareTo(expected.getLateFees())!=0))
                throw new IllegalArgumentException("This account changed after the preview. Refresh and preview the settlement again.");
            long id = new SettlementDao(c).insert(snapshot);
            // Lease stays active - can still collect payments
            return new DepositSettlement(id, lease, moveOut, snapshot.getDepositHeld(), snapshot.getAdvanceCredit(),
                    snapshot.getUnpaidRent(), snapshot.getLateFees(), damages, description, "Pending", user.getId());
        });
    }

    public DepositSettlement approveSettlement(long lease, LocalDate moveOut, BigDecimal damages, String description) {
        return approveSettlement(lease, moveOut, damages, description, null);
    }
    public DepositSettlement approveSettlement(DepositSettlement preview) {
        return approveSettlement(preview.getLeaseId(), preview.getMoveOutDate(), preview.getDamages(), preview.getDamageDescription(), preview);
    }
    private DepositSettlement approveSettlement(long lease, LocalDate moveOut, BigDecimal damages, String description, DepositSettlement expected) {
        require(Permission.SETTLEMENTS);
        if (moveOut == null || moveOut.isAfter(today())) throw new IllegalArgumentException("Move-out date must be today or earlier.");
        return database.write(c -> {
            RentalData data = RentalData.load(c); Lease active = active(data, lease);
            DepositSettlement existing = data.settlement(lease);
            if (existing != null) {
                if (existing.getAmountOwed().signum() > 0)
                    throw new IllegalArgumentException("Tenant still owes " + existing.getAmountOwed() + ". Collect payment before closing lease.");
                new LeaseDao(c).end(lease);
                new UnitDao(c).status(active.getUnit().getId(), "Vacant");
                return existing;
            }
            DepositSettlement snapshot = data.preview(lease, moveOut, damages, description, user.getId());
            if (expected != null && (snapshot.getDepositHeld().compareTo(expected.getDepositHeld())!=0
                    || snapshot.getAdvanceCredit().compareTo(expected.getAdvanceCredit())!=0
                    || snapshot.getUnpaidRent().compareTo(expected.getUnpaidRent())!=0
                    || snapshot.getLateFees().compareTo(expected.getLateFees())!=0))
                throw new IllegalArgumentException("This account changed after the preview. Refresh and preview the settlement again.");
            String status = snapshot.getRefund().signum() > 0 ? "Pending" : "Paid";
            DepositSettlement toInsert = new DepositSettlement(0, lease, moveOut, snapshot.getDepositHeld(), snapshot.getAdvanceCredit(),
                    snapshot.getUnpaidRent(), snapshot.getLateFees(), damages, description, status, user.getId());
            long id = new SettlementDao(c).insert(toInsert);
            new LeaseDao(c).end(lease);
            new UnitDao(c).status(active.getUnit().getId(), "Vacant");
            return new DepositSettlement(id, lease, moveOut, snapshot.getDepositHeld(), snapshot.getAdvanceCredit(),
                    snapshot.getUnpaidRent(), snapshot.getLateFees(), damages, description, status, user.getId());
        });
    }
    public void markRefundPaid(long id) {
        require(Permission.SETTLEMENTS);
        database.write(c -> {
            DepositSettlement s = RentalData.load(c).getSettlements().stream().filter(x -> x.getId()==id)
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Select a settlement."));
            if (s.getRefund().signum()==0) throw new IllegalArgumentException("This settlement has no refund to pay.");
            new SettlementDao(c).markRefundPaid(id); return null;
        });
    }

    public void recordSettlementCollection(long settlementId, BigDecimal amount) {
        require(Permission.PAYMENTS);
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        database.write(c -> {
            RentalData data = RentalData.load(c);
            DepositSettlement s = data.getSettlements().stream().filter(x -> x.getId() == settlementId)
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Select a settlement."));
            if (s.getAmountOwed().signum() <= 0) throw new IllegalArgumentException("Nothing owed to collect.");
            if (amount.compareTo(s.getAmountOwed()) > 0)
                throw new IllegalArgumentException("Amount exceeds amount owed (" + s.getAmountOwed() + ").");

            // Record as advance payment for audit trail
            Lease lease = data.lease(s.getLeaseId());
            String receipt = "SETTLE-" + settlementId + "-" + UUID.randomUUID();
            BigDecimal basis = lease.getMonthlyRent();
            int units = 1;
            try { units = amount.divide(basis, 0, java.math.RoundingMode.CEILING).intValueExact(); }
            catch (Exception ex) { units = 1; }
            LocalDate payDate = s.getMoveOutDate();
            Payment p = PaymentDao.payment("Advance payment", 0, s.getLeaseId(), null, amount, payDate, receipt, user.getId(), basis, units);
            new PaymentDao(c).insert(p);
            allocateAdvances(c, s.getLeaseId());

            // Deduct from settlement owed: rent, then fees, then remaining to advance credit
            BigDecimal remaining = amount;
            BigDecimal newRent = s.getUnpaidRent();
            BigDecimal newFees = s.getLateFees();
            BigDecimal newAdvance = s.getAdvanceCredit();
            BigDecimal rentDeduct = remaining.min(newRent);
            newRent = newRent.subtract(rentDeduct);
            remaining = remaining.subtract(rentDeduct);
            BigDecimal feeDeduct = remaining.min(newFees);
            newFees = newFees.subtract(feeDeduct);
            remaining = remaining.subtract(feeDeduct);
            if (remaining.signum() > 0) newAdvance = newAdvance.add(remaining);

            new SettlementDao(c).updateAmounts(settlementId, newAdvance, newRent, newFees);
            return null;
        });
    }
    private static Lease active(RentalData data, long id) {
        Lease lease = data.lease(id);
        if (!lease.isActive()) throw new IllegalArgumentException("This lease has already ended.");
        return lease;
    }
}
