package com.cybersicilian.exile.rules;

import java.util.Locale;
import java.util.Optional;

/**
 * The four food tiers (Flora, fauna and food tab: The four tiers). Density multiplies a food's nutrients per
 * calorie; only campfire, cooked and complex foods count as dishes for the variety bonus and variety hearts, and a
 * complex dish counts twice towards the hearts.
 */
public enum FoodTier {
    RAW(1.0, 0), CAMPFIRE(1.25, 1), COOKED(1.5, 1), COMPLEX(2.0, 2);

    private final double density;
    private final int heartPoints;

    FoodTier(double density, int heartPoints) {
        this.density = density;
        this.heartPoints = heartPoints;
    }

    /** The multiplier on nutrients per calorie: 1.0, 1.25, 1.5, 2.0. */
    public double density() { return density; }

    /** Whether this tier counts as a dish (for the meals variety bonus and variety hearts). */
    public boolean isDish() { return this != RAW; }

    /** What one distinct dish of this tier adds towards variety hearts: 0, 1, 1, 2. */
    public int heartPoints() { return heartPoints; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Optional<FoodTier> byId(String id) {
        try {
            return Optional.of(valueOf(id.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
