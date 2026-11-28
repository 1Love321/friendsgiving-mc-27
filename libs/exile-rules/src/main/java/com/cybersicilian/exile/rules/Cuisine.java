package com.cybersicilian.exile.rules;

import java.util.Map;
import java.util.Optional;

/**
 * The small rules of eating and cooking (Design tab: Calories and cuisine; food tab: The four tiers, Food-variety
 * hearts; Skills and perks tab: Cooking). Numbers come from {@link FoodConfig}.
 */
public final class Cuisine {
    private Cuisine() {}

    // ---- Calories ------------------------------------------------------------------------------------------

    /** "Low calories slow you down": the movement speed share lost at this reserve fill (0 when well fed). */
    public static double slowdown(double fraction, FoodConfig cfg) {
        double slow = 0;
        for (int i = 0; i < cfg.slowBelow().length; i++) {
            double t = cfg.slowBelow()[i];
            boolean below = t <= 0 ? fraction <= 0 : fraction < t;
            if (below) slow = Math.max(slow, cfg.slowBy()[i]);
        }
        return slow;
    }

    /** Whether a starvation hurt is due: at zero calories, once every interval. */
    public static boolean starveHurtDue(boolean empty, long secondsStarving, FoodConfig cfg) {
        return empty && secondsStarving > 0 && secondsStarving % cfg.starveIntervalSeconds() == 0;
    }

    // ---- Eating --------------------------------------------------------------------------------------------

    /** The quality a meal enters the stomach at: its spoilage stage's share times its dish quality. */
    public static double mealQuality(Spoilage.Stage stage, int grade, FoodConfig cfg) {
        return stage.quality() * gradeQuality(grade, cfg);
    }

    /** The chance a meal gives food poisoning: the food's own (raw meat, fish), or the Spoiling chance, whichever is higher. */
    public static double poisonChance(Food food, Spoilage.Stage stage, FoodConfig cfg) {
        double spoiled = stage.ordinal() >= Spoilage.Stage.SPOILING.ordinal() ? cfg.spoilingPoisonChance() : 0;
        return Math.max(food.poisonChance(), spoiled);
    }

    // ---- Cooking quality -----------------------------------------------------------------------------------

    /**
     * The quality grades a cook's Cooking level gives on average: one at Cooking 10, plus the flat bonus that grows
     * to +2 at 99 (more with the root node's ranks), plus one for the Signature Dish perk on its dish.
     */
    public static double expectedGrades(int cookingLevel, int rootRanks, boolean signatureDish, FoodConfig cfg) {
        double g = cookingLevel >= cfg.gradeLevel() ? 1 : 0;
        g += FlatBonus.at(cfg.gradesAt99(), cookingLevel, rootRanks);
        if (signatureDish) g += 1;
        return g;
    }

    /**
     * Rolls a dish's grade: the whole grades always, the fraction as a chance of one more. At Cooking 99 a dish
     * also has a chance to be perfect (the top grade). {@code roll} and {@code perfectRoll} are uniform in [0, 1).
     */
    public static int rollGrade(int cookingLevel, int rootRanks, boolean signatureDish, double roll, double perfectRoll, FoodConfig cfg) {
        if (cookingLevel >= XpCurve.MAX_LEVEL && perfectRoll < cfg.perfectChanceAt99()) return cfg.maxGrade();
        double g = expectedGrades(cookingLevel, rootRanks, signatureDish, cfg);
        int whole = (int) Math.floor(g);
        if (roll < g - whole) whole++;
        return Math.max(0, Math.min(cfg.maxGrade(), whole));
    }

    /** "More nutrients from the same ingredients": a dish's nutrient share at a grade (1.0 at grade 0). */
    public static double gradeQuality(int grade, FoodConfig cfg) {
        return 1.0 + cfg.nutrientsPerGrade() * Math.max(0, Math.min(cfg.maxGrade(), grade));
    }

    /** The kitchen grid ring a cook's base Cooking level reaches (boosts never raise it). */
    public static int kitchenRing(int baseCookingLevel) { return SkillRules.ringCap(baseCookingLevel); }

    // ---- Dish boosts ---------------------------------------------------------------------------------------

    /** A dish's boost as the food table gives it: which skill, how many levels, for how many minutes. */
    public record BoostSpec(Skill skill, int amount, double minutes) {
        public BoostSpec {
            if (!SkillRules.BoostSource.DISH.canBoost(skill)) throw new IllegalArgumentException("dishes cannot boost " + skill.id());
            amount = Math.max(1, Math.min(SkillRules.MAX_BOOST, amount));
        }
    }

    /**
     * The boost eating a dish gives (food tab: dish buffs come only from complex dishes; cooked dishes give a small
     * one at Cooking 60). Cooking 60 makes buffs last longer; Master Chef lifts the boost one level. Never a Fight
     * skill: {@link SkillRules.BoostSource#DISH} refuses them.
     */
    public static Optional<SkillRules.Boost> dishBoost(BoostSpec spec, FoodTier tier, int cookLevel, boolean masterChef,
                                                      long nowTick, FoodConfig cfg) {
        if (spec == null) return Optional.empty();
        int amount;
        if (tier == FoodTier.COMPLEX) amount = spec.amount();
        else if (tier == FoodTier.COOKED && cookLevel >= cfg.cookedBoostLevel()) amount = 1;
        else return Optional.empty();
        if (masterChef) amount = Math.min(SkillRules.MAX_BOOST, amount + 1);
        double minutes = spec.minutes() * (cookLevel >= cfg.longerBuffsLevel() ? cfg.longerBuffsFactor() : 1.0);
        long until = nowTick + (long) Math.round(minutes * 60 * 20);
        return Optional.of(new SkillRules.Boost(spec.skill(), amount, SkillRules.BoostSource.DISH, until));
    }

    /** Of an old and a new boost on one skill, the one that stays: the higher, and the later on a tie. */
    public static SkillRules.Boost stronger(SkillRules.Boost old, SkillRules.Boost now, long nowTick) {
        if (old == null || old.untilTick() <= nowTick) return now;
        if (now.amount() != old.amount()) return now.amount() > old.amount() ? now : old;
        return now.untilTick() >= old.untilTick() ? now : old;
    }

    // ---- Variety hearts ------------------------------------------------------------------------------------

    /** Points from every distinct dish ever eaten: campfire and cooked 1, complex 2, raw 0. */
    public static int heartPoints(Map<String, FoodTier> eatenEver) {
        int p = 0;
        for (FoodTier t : eatenEver.values()) p += t.heartPoints();
        return p;
    }

    /** Extra hearts from variety: half a heart per 8 points, up to 10 hearts. */
    public static double varietyHearts(int points, FoodConfig cfg) {
        double h = (points / cfg.heartPointsPerHalfHeart()) * 0.5;
        return Math.min(cfg.maxVarietyHearts(), h);
    }

    /** Cooking XP for a dish: the recipe's own when it gives one, else the tier default. */
    public static double cookingXp(Double recipeXp, FoodTier tier, FoodConfig cfg) {
        return recipeXp != null && recipeXp > 0 ? recipeXp : cfg.xpFor(tier);
    }
}
