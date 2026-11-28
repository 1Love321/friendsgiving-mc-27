package com.cybersicilian.exile.rules;

/**
 * Every tunable number of the food system in one place (Design tab: Calories and cuisine; Flora, fauna and food
 * tab; Skills and perks tab, Cooking). Kept apart from {@link RulesConfig} so the food and skill systems merge
 * cleanly. Numbers the tabs do not give are first drafts, marked "draft" below.
 *
 * @param repeatStep            draft: each earlier serving of a food still in the stomach takes this share off a new
 *                              serving's nutrients ("eating the same thing again counts for less")
 * @param repeatFloor           draft: the least a repeated serving still counts for
 * @param slowBelow             draft: calorie reserve fractions below which movement slows (descending)
 * @param slowBy                draft: the movement speed share lost below each of those fractions
 * @param starveIntervalSeconds draft: seconds between starvation hurts at zero calories
 * @param starveDamage          draft: damage per starvation hurt
 * @param spoilingPoisonChance  draft: chance a Spoiling meal gives food poisoning
 * @param heartPointsPerHalfHeart food tab: every 8 distinct dish points add half a heart
 * @param maxVarietyHearts      food tab: up to 10 extra hearts
 * @param gradeLevel            Skills tab: Cooking 10 gives one quality grade
 * @param gradesAt99            Skills tab: the Cooking flat bonus, +2 quality grades at 99
 * @param nutrientsPerGrade     draft: each quality grade adds this share of the dish's nutrients
 * @param maxGrade              draft: the top grade (a perfect dish)
 * @param perfectChanceAt99     draft: Cooking 99's chance of a perfect dish
 * @param cookedBoostLevel      food tab: cooked dishes give a small boost once their cook has Cooking 60
 * @param longerBuffsLevel      Skills tab: Cooking 60 makes dish buffs last longer
 * @param longerBuffsFactor     draft: by this factor
 * @param tierXp                draft: Cooking XP per dish by tier (raw, campfire, cooked, complex) when a recipe gives none
 * @param speedPerAppliance     draft: each appliance kind past the first cuts kitchen cook time by this share
 * @param minTimeFactor         draft: the shortest a kitchen makes a dish, as a share of its base time
 * @param maxKitchenBlocks      draft: touching appliances that join one kitchen, at most
 */
public record FoodConfig(
        double repeatStep,
        double repeatFloor,
        double[] slowBelow,
        double[] slowBy,
        int starveIntervalSeconds,
        float starveDamage,
        double spoilingPoisonChance,
        int heartPointsPerHalfHeart,
        double maxVarietyHearts,
        int gradeLevel,
        double gradesAt99,
        double nutrientsPerGrade,
        int maxGrade,
        double perfectChanceAt99,
        int cookedBoostLevel,
        int longerBuffsLevel,
        double longerBuffsFactor,
        double[] tierXp,
        double speedPerAppliance,
        double minTimeFactor,
        int maxKitchenBlocks) {

    public static final FoodConfig DEFAULTS = new FoodConfig(
            0.15, 0.4,
            new double[] {0.25, 0.10, 0.0},
            new double[] {0.10, 0.25, 0.40},
            4, 1.0f,
            0.25,
            8, 10.0,
            10, 2.0, 0.10, 5, 0.10,
            60, 60, 1.5,
            new double[] {0, 4, 10, 25},
            0.08, 0.5, 64);

    /** The default Cooking XP for a dish of this tier. */
    public double xpFor(FoodTier tier) { return tierXp[tier.ordinal()]; }
}
