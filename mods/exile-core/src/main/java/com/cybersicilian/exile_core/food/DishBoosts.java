package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.SkillRules;
import com.cybersicilian.exile_core.data.ExileXp;
import net.minecraft.server.level.ServerPlayer;

/**
 * Dish boosts (Skills and perks tab: temporary boosts; dishes boost gathering and making skills +1 to +5). The skill
 * system reads a player's active dish boost here for a skill's boosted level. A boost never opens a grid ring or
 * gives character XP, so ring checks use the base level.
 */
public final class DishBoosts {
    private DishBoosts() {}

    /** The active dish boost on {@code skill} (0 when none; always 0 for Fight skills). */
    public static int boost(ServerPlayer player, Skill skill) {
        SkillRules.Boost b = ExileXp.of(player).progress().boosts().get(skill);
        return b == null || b.source() != SkillRules.BoostSource.DISH || b.untilTick() <= player.level().getGameTime() ? 0 : b.amount();
    }
}
