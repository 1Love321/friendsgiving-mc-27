package com.cybersicilian.exile.rules;

/** meals x home, clamped (design bible: 0.5x to 6x). */
public final class XpMultiplier {
    private XpMultiplier() {}

    public static double of(double meals, double home, RulesConfig cfg) {
        return Math.max(cfg.multiplierMin(), Math.min(cfg.multiplierMax(), meals * home));
    }

    /** XP actually awarded for an action, rounded down; zero calories stops skill gain. */
    public static long award(double baseXp, double multiplier, boolean hasCalories) {
        if (!hasCalories || baseXp <= 0) return 0;
        return (long) Math.floor(baseXp * multiplier);
    }
}
