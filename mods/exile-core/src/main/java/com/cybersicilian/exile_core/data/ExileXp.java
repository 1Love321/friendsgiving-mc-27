package com.cybersicilian.exile_core.data;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.XpMultiplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** The one door every skill XP award goes through: meals x home multiplier, and no calories, no XP. */
public final class ExileXp {
    private ExileXp() {}

    public static PlayerData of(ServerPlayer player) { return player.getData(ExileAttachments.PLAYER); }

    /** Awards {@code baseXp} to {@code skill}; returns the XP actually given. */
    public static long award(ServerPlayer player, Skill skill, double baseXp) {
        PlayerData data = of(player);
        long given = XpMultiplier.award(baseXp, data.multiplier(), !data.calories().empty());
        if (given <= 0) return 0;
        int newLevel = data.addXp(skill, given);
        if (newLevel > 0) {
            player.displayClientMessage(Component.translatable("exile_core.level_up",
                    Component.translatable("exile_core.skill." + skill.id()), newLevel), true);
        }
        return given;
    }
}
