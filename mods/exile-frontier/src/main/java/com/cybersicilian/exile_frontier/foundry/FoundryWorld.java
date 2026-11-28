package com.cybersicilian.exile_frontier.foundry;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import com.cybersicilian.exile_frontier.resident.ResidentDefinition;
import com.cybersicilian.exile_frontier.resident.ResidentDefinitions;
import com.cybersicilian.exile_frontier.resident.ResidentEntity;
import com.cybersicilian.exile_frontier.resident.TownData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Builds the Sunken Foundry the first time a world starts, and seats its two captives. */
public final class FoundryWorld {
    private FoundryWorld() {
    }

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent event) {
        ServerLevel overworld = event.getServer().overworld();
        TownData town = TownData.get(event.getServer());
        if (town.foundryBuilt()) {
            return;
        }
        ExileFrontier.LOG.info("Building the Sunken Foundry at the world's center");
        overworld.getChunk(0, 0); // make sure the center is generated before reading its height
        FoundryBuilder.Layout layout = new FoundryBuilder(overworld).build();
        town.recordFoundry(layout.keeper(), layout.descent());
        town.recordSeals(layout.seals(), layout.top(), layout.bottom());
        seat(overworld, BoundCaptives.ARCHIVIST, layout.archivist());
        seat(overworld, BoundCaptives.MECHANIST, layout.mechanist());
        // Build the Nether landing now too, so the first trip down doesn't stall and it's there to see.
        ServerLevel nether = event.getServer().getLevel(Level.NETHER);
        if (nether != null && town.netherLanding() == null) {
            town.recordNetherLanding(FoundryBuilder.buildNetherLanding(nether, DescentGateBlock.LANDING));
        }
    }

    private static void seat(ServerLevel level, String rawId, BlockPos at) {
        ResourceLocation id = ResourceLocation.parse(rawId);
        ResidentDefinition def = ResidentDefinitions.get(id);
        if (def == null) {
            ExileFrontier.LOG.warn("No resident definition for {}, so the Foundry has no captive there", id);
            return;
        }
        ResidentEntity captive = FrontierRegistries.RESIDENT.get().spawn(level, at, MobSpawnType.STRUCTURE);
        if (captive != null) {
            captive.bind(id, def);
            captive.setPersistenceRequired();
        }
    }
}
