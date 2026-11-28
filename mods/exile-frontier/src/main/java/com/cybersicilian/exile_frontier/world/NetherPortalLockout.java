package com.cybersicilian.exile_frontier.world;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Nether portal frames never light. The only way into the Nether is the Descent at the bottom of the Sunken
 * Foundry, past the Foundry Keeper (pack plan: "The Sunken Foundry is the pack's great dungeon").
 */
public final class NetherPortalLockout {
    private NetherPortalLockout() {
    }

    @SubscribeEvent
    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        event.setCanceled(true);
    }
}
