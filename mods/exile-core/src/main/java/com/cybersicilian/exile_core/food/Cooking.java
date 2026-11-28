package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Cuisine;
import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile.rules.FoodTier;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.SkillRules;
import com.cybersicilian.exile_core.data.ExileXp;
import com.cybersicilian.exile_core.data.FoodTable;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Cooking a dish (Skills and perks tab: Cooking; "every action trains exactly one skill. Cooking a dish trains
 * Cooking, even at a Create mixer"). Every kitchen, the Cook's Table, a furnace or a Create machine run by a player,
 * goes through {@link #dishCooked}: it stamps the dish with today's batch day and the cook's quality grade, and
 * trains Cooking through {@link ExileXp#award}. A machine running on its own passes no cook and trains nothing.
 */
public final class Cooking {
    private Cooking() {}

    /** The cook's base Cooking level (sets the kitchen ring) and with dish boosts (sets quality). */
    public static int baseLevel(ServerPlayer cook) { return ExileXp.of(cook).level(Skill.COOKING); }

    public static int qualityLevel(ServerPlayer cook) {
        return baseLevel(cook) + DishBoosts.boost(cook, Skill.COOKING);
    }

    /** Rolls a grade for this cook. Perks (Signature Dish, root ranks) join when the perk system lands. */
    public static int rollGrade(ServerPlayer cook) {
        return Cuisine.rollGrade(qualityLevel(cook), 0, false, cook.getRandom().nextDouble(), cook.getRandom().nextDouble(), ExileFood.CFG);
    }

    /**
     * The hook for every cooking station, including the Create mixer and press: {@code output} has just been made.
     * With a cook, the dish gets the cook's grade and Cooking XP ({@code baseXp}, or the tier default when null,
     * five times the first time this cook makes it). Without one (a machine on its own) it is stamped at grade 0.
     * Returns the same stack, stamped.
     */
    public static ItemStack dishCooked(@Nullable ServerPlayer cook, ItemStack output, Level level, @Nullable Double baseXp) {
        if (output.isEmpty()) return output;
        if (cook == null) return FoodStacks.stampCooked(output, level, 0, 0);
        return dishCooked(cook, output, level, baseXp, rollGrade(cook), baseLevel(cook));
    }

    /** As {@link #dishCooked(ServerPlayer, ItemStack, Level, Double)}, with the grade rolled when cooking began. */
    public static ItemStack dishCooked(ServerPlayer cook, ItemStack output, Level level, @Nullable Double baseXp,
                                       int grade, int cookLevel) {
        FoodStacks.stampCooked(output, level, grade, cookLevel);
        Food food = FoodStacks.food(output);
        FoodTier tier = food == null ? FoodTier.RAW : food.tier();
        FoodTable.Entry row = FoodTable.INSTANCE.entry(output.getItem());
        double xp = Cuisine.cookingXp(baseXp != null ? baseXp : row == null ? null : row.xp(), tier, ExileFood.CFG);
        if (xp <= 0) return output;
        boolean first = ExileXp.of(cook).progress().first("cook:" + (food == null ? output.getItem().toString() : food.id())) > 1;
        ExileXp.award(cook, Skill.COOKING, xp * (output.getCount() + (first ? SkillRules.FIRST_MULTIPLIER - 1.0 : 0.0)));
        return output;
    }
}
