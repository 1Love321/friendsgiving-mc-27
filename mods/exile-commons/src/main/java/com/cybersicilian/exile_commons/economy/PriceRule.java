package com.cybersicilian.exile_commons.economy;

/**
 * Price follows stock: price = base x clamp((target / stock)^0.6, 0.25, 4).
 */
public final class PriceRule {
    public static final double EXPONENT = 0.6;
    public static final double FLOOR = 0.25;
    public static final double CEILING = 4.0;
    /** Target stock is this many days of use. */
    public static final double TARGET_DAYS = 4.0;

    private PriceRule() {
    }

    /** Multiplier on base value for a stock level. */
    public static double multiplier(double stock, double target) {
        if (target <= 0) {
            return FLOOR; // nobody wants it here
        }
        if (stock <= 0) {
            return CEILING;
        }
        double m = Math.pow(target / stock, EXPONENT);
        return Math.max(FLOOR, Math.min(CEILING, m));
    }

    /** Unit price in copper, never below 1. */
    public static long unitPrice(long base, double stock, double target) {
        return Math.max(1L, Math.round(base * multiplier(stock, target)));
    }
}
