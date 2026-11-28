package com.cybersicilian.exile_core.event;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.data.ExileXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * A monster's Exile level (Content design spec: one level 1 to 100, from where it spawns). The spawner that sets
 * levels writes the int tag {@code exile_core:level} into the entity's persistent data; until a monster has one,
 * it counts as level with the player's skill, so the gap factor is 1.
 */
public final class MobLevels {
    public static final String TAG = "exile_core:level";

    private MobLevels() {}

    public static int of(Entity mob, ServerPlayer player, Skill skill) {
        if (mob.getPersistentData().contains(TAG)) return mob.getPersistentData().getInt(TAG);
        return ExileXp.of(player).level(skill);
    }
}
