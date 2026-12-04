package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class Lease {
    private final long id;
    private final Tenant tenant;
    private final Unit unit;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal monthlyRent;
    private final BigDecimal depositRequired;
    private final BigDecimal advanceRequired;
    private final BigDecimal dailyLateFee;
    private final String status;

    public Lease(long id, Tenant tenant, Unit unit, LocalDate start, LocalDate end,
                 BigDecimal rent, BigDecimal deposit, BigDecimal advance, BigDecimal dailyFee, String status) {
        this.id = id;
        this.tenant = Objects.requireNonNull(tenant, "Select a tenant.");
        this.unit = Objects.requireNonNull(unit, "Select a unit.");
        if (start == null || end == null || !end.isAfter(start))
            throw new IllegalArgumentException("Lease end date must be after the start date.");
        if (end.isAfter(start.plusYears(20))) throw new IllegalArgumentException("A lease can span at most 20 years.");
        this.startDate = start;
        this.endDate = end;
        this.monthlyRent = Validation.money(rent, "Monthly rent", true);
        this.depositRequired = Validation.money(deposit, "Security deposit", false);
        this.advanceRequired = Validation.money(advance, "Required advance", false);
        this.dailyLateFee = Validation.money(dailyFee, "Daily late fee", false);
        if (!"Active".equals(status) && !"Ended".equals(status)) throw new IllegalArgumentException("Invalid lease status.");
        this.status = status;
    }

    public long getId() { return id; }
    public Tenant getTenant() { return tenant; }
    public Unit getUnit() { return unit; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public BigDecimal getDepositRequired() { return depositRequired; }
    public BigDecimal getAdvanceRequired() { return advanceRequired; }
    public BigDecimal getDailyLateFee() { return dailyLateFee; }
    public String getStatus() { return status; }
    public boolean isActive() { return "Active".equals(status); }
}
