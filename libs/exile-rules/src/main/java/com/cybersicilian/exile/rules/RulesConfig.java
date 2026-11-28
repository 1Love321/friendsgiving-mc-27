package com.cybersicilian.exile.rules;

/**
 * Every tunable number in one place (design bible: Content design spec). Exile Core loads overrides from its
 * config file; these are the defaults.
 */
public record RulesConfig(
        int maxCalories,
        int stomachWindowCalories,
        double mealsMin,
        double mealsMax,
        double maxBalance,
        double densityCap,
        double varietyPerDish,
        int varietyMaxDishes,
        int varietyMinCalories,
        double homeMax,
        double homeHalfScore,
        double multiplierMin,
        double multiplierMax,
        double monsterGrowth,
        double bossExtraPerPlayer) {

    public static final RulesConfig DEFAULTS = new RulesConfig(
            3000,   // Eco's calorie reserve
            6000,   // the stomach remembers about two days of eating
            0.5, 2.0,
            1.5,    // Eco's balanced-diet cap
            100.0,  // average nutrient total, after tier density, that counts as fully dense (complex dishes reach it)
            0.04, 10, 200,
            3.0, 60.0,
            0.5, 6.0,
            1.045,
            0.75);
}
