package com.cybersicilian.exile_wilderness.client;

import com.cybersicilian.exile_wilderness.ExileWilderness;
import com.cybersicilian.exile_wilderness.block.WildBlocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Redwood needles keep one deep evergreen tint everywhere, like spruce, rather than the biome's foliage colour. */
@EventBusSubscriber(modid = ExileWilderness.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WildClient {
    static final int NEEDLES = 0x4F7A45;

    private WildClient() {
    }

    @SubscribeEvent
    static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> NEEDLES, WildBlocks.REDWOOD_LEAVES.get());
    }

    @SubscribeEvent
    static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> NEEDLES, WildBlocks.REDWOOD_LEAVES.get());
    }
}
