package com.cybersicilian.exile_commons.world;

import com.cybersicilian.exile_commons.ExileCommons;
import com.cybersicilian.exile_commons.keeping.ChunkKeeping;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** Forces (or releases) the chunks of a claim. Tickets are re-checked every in-game day by {@link DailyTick}. */
public final class Keeping {
    // Saved tickets are kept on load; the next daily upkeep drops any claim that is no longer paid for.
    public static final TicketController CONTROLLER = new TicketController(ExileCommons.id("keeping"), (level, helper) -> {
    });

    private Keeping() {
    }

    public static void registerController(RegisterTicketControllersEvent event) {
        event.register(CONTROLLER);
    }

    public static void apply(ServerLevel level, ChunkKeeping.Claim claim, boolean keep) {
        for (int dx = -claim.radius; dx <= claim.radius; dx++) {
            for (int dz = -claim.radius; dz <= claim.radius; dz++) {
                CONTROLLER.forceChunk(level, claim.id, claim.chunkX + dx, claim.chunkZ + dz, keep, true);
            }
        }
    }
}
