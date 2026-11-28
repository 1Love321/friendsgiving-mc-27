package com.cybersicilian.exile.rules;

/** One food's profile, from the pack's food table: calories, nutrients and days until it spoils. */
public record Food(String id, int calories, Nutrients nutrients, double spoilDays) {
    public Food {
        if (calories < 0) throw new IllegalArgumentException("calories must be >= 0");
    }

    /** A fresh-to-spoiled factor in [0, 1]: 1 when fresh, 0 when spoiled. Quality falls linearly. */
    public static double freshness(double ageDays, double spoilDays) {
        if (spoilDays <= 0) return 1.0;
        return Math.max(0.0, 1.0 - ageDays / spoilDays);
    }
}
