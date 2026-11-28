package com.cybersicilian.exile_core.event;

import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;

/**
 * The pack has no vanilla XP (design bible: What the pack removes). Orbs never spawn and the player's XP bar
 * never moves; enchanting and anvils are paid in Resonance by Exile Tinkers instead.
 */
public final class VanillaXpRemoval {
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ExperienceOrb) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onXpChange(PlayerXpEvent.XpChange event) { event.setCanceled(true); }

    @SubscribeEvent
    public void onLevelChange(PlayerXpEvent.LevelChange event) { event.setCanceled(true); }

    @SubscribeEvent
    public void onPickup(PlayerXpEvent.PickupXp event) {
        event.setCanceled(true);
        event.getOrb().discard();
    }
}
