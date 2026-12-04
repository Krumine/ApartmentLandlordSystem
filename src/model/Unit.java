package model;

import java.math.BigDecimal;
import java.util.Set;

public final class Unit {
    private final long id;
    private final String number;
    private final String description;
    private final BigDecimal monthlyRate;
    private final String status;

    public Unit(long id, String number, String description, BigDecimal monthlyRate, String status) {
        this.id = id;
        this.number = Validation.text(number, "Unit number", 30);
        this.description = Validation.optional(description, "Description", 255);
        this.monthlyRate = Validation.money(monthlyRate, "Monthly rate", true);
        if (!Set.of("Vacant", "Occupied", "Under repair").contains(status))
            throw new IllegalArgumentException("Choose a valid unit status.");
        this.status = status;
    }

    public long getId() { return id; }
    public String getNumber() { return number; }
    public String getDescription() { return description; }
    public BigDecimal getMonthlyRate() { return monthlyRate; }
    public String getStatus() { return status; }
}