package com.cybersicilian.exile_core.food;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Fired on the NeoForge game bus when starving hurts a player at zero calories (Design tab: at zero you can't gain
 * skill XP or craft, and starving hurts the torso). The body system listens, hurts the torso and cancels it; if
 * nothing cancels it, the player takes plain starvation damage.
 */
public final class StarvingEvent extends PlayerEvent implements ICancellableEvent {
    private final float damage;
    private final long secondsStarving;

    public StarvingEvent(Player player, float damage, long secondsStarving) {
        super(player);
        this.damage = damage;
        this.secondsStarving = secondsStarving;
    }

    public float getDamage() { return damage; }

    public long getSecondsStarving() { return secondsStarving; }
}
