package com.cybersicilian.exile.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class StomachTest {
    private final RulesConfig cfg = RulesConfig.DEFAULTS;
    private final Food raw = new Food("raw_beef", 300, new Nutrients(0, 6, 4, 0), 3);
    private final Food stew = new Food("beef_stew", 900, new Nutrients(12, 18, 12, 15), Spoilage.FoodGroup.COOKED.shelf(), FoodTier.COMPLEX);
    private final Food salad = new Food("salad", 400, new Nutrients(6, 2, 2, 18), Spoilage.FoodGroup.FRUIT.shelf(), FoodTier.COOKED);
    private final Food bread = new Food("bread", 600, new Nutrients(24, 5, 2, 2), Spoilage.FoodGroup.BREAD.shelf(), FoodTier.COOKED);
    private final Food pie = new Food("berry_pie", 700, new Nutrients(18, 3, 9, 12), Spoilage.FoodGroup.COOKED.shelf(), FoodTier.COMPLEX);

    @Test
    void emptyStomachGivesTheMinimum() {
        assertEquals(cfg.mealsMin(), new Stomach(cfg).mealsMultiplier());
    }

    @Test
    void oneRawFoodOverAndOverIsPoor() {
        Stomach s = new Stomach(cfg);
        for (int i = 0; i < 10; i++) s.eat(raw, 1.0);
        double m = s.mealsMultiplier();
        assertTrue(m < 0.8, "raw monotony should be poor, was " + m);
    }

    @Test
    void variedCookedBalancedDietIsNearTheTop() {
        Stomach s = new Stomach(cfg);
        for (Food f : new Food[] {stew, salad, bread, pie, stew, salad}) s.eat(f, 1.0);
        double m = s.mealsMultiplier();
        assertTrue(m > 1.6 && m <= cfg.mealsMax(), "varied diet should be strong, was " + m);
        assertTrue(s.balance() > 1.35);
    }

    @Test
    void varietyBeatsRepetitionAtTheSameNutrients() {
        Stomach same = new Stomach(cfg);
        for (int i = 0; i < 4; i++) same.eat(stew, 1.0);
        Stomach mixed = new Stomach(cfg);
        for (Food f : new Food[] {stew, salad, bread, pie}) mixed.eat(f, 1.0);
        assertTrue(mixed.variety() > same.variety());
    }

    @Test
    void spoiledFoodCountsForLess() {
        Stomach fresh = new Stomach(cfg);
        fresh.eat(stew, 1.0);
        Stomach stale = new Stomach(cfg);
        stale.eat(stew, Food.freshness(3, stew.spoilDays()));
        assertTrue(stale.density() < fresh.density());
    }

    @Test
    void windowForgetsOldMeals() {
        Stomach s = new Stomach(cfg);
        for (int i = 0; i < 30; i++) s.eat(raw, 1.0);
        assertTrue(s.totalCalories() <= cfg.stomachWindowCalories());
    }

    @Test
    void calorieReserveSpendsAndRefills() {
        CalorieReserve r = new CalorieReserve(cfg.maxCalories(), 100);
        assertFalse(r.trySpend(150));
        assertTrue(r.trySpend(60));
        assertEquals(40, r.calories(), 1e-9);
        assertEquals(40, r.drain(100), 1e-9);
        assertTrue(r.empty());
        assertEquals(3000, r.eat(5000), 1e-9);
        assertEquals(1.0, r.fraction(), 1e-9);
        assertEquals(0, XpMultiplier.award(100, 3.0, false));
        assertEquals(300, XpMultiplier.award(100, 3.0, true));
    }
}
