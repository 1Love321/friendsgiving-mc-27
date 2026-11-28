package com.cybersicilian.exile_frontier.client;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ExileFrontier.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FrontierClient {
    private FrontierClient() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FrontierRegistries.RESIDENT.get(), ResidentRenderer::new);
        event.registerEntityRenderer(FrontierRegistries.TOLLING_RING.get(), BellRingRenderer::ring);
        event.registerEntityRenderer(FrontierRegistries.TOLLING_BELL.get(), BellRingRenderer::single);
    }
}
