package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Shared domain validation. Money is always stored with two decimal places. */
public final class Validation {
    public static final BigDecimal ZERO = new BigDecimal("0.00");

    private Validation() { }

    public static String text(String value, String name, int max) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(name + " is required.");
        return optional(result, name, max);
    }

    public static String optional(String value, String name, int max) {
        String result = value == null ? "" : value.trim();
        if (result.length() > max) throw new IllegalArgumentException(name + " is too long (maximum " + max + ").");
        return result;
    }

    public static BigDecimal money(BigDecimal value, String name, boolean positive) {
        if (value == null) throw new IllegalArgumentException(name + " is required.");
        try {
            value = value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(name + " must have at most two decimal places.");
        }
        if (value.signum() < 0 || (positive && value.signum() == 0))
            throw new IllegalArgumentException(name + (positive ? " must be greater than zero." : " cannot be negative."));
        if (value.compareTo(new BigDecimal("9999999999.99")) > 0)
            throw new IllegalArgumentException(name + " exceeds the supported amount.");
        return value;
    }
}
