package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile_core.storage.client.StockpileClient;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Wires the live stockpile: its messages and the block-update watcher. Kept apart from {@link StorageRegistry}. */
public final class StockpileNet {
    private StockpileNet() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1")
                .playToClient(StockpilePayloads.View.TYPE, StockpilePayloads.View.CODEC,
                        (msg, ctx) -> ctx.enqueueWork(() -> StockpileClient.openView(msg)))
                .playToClient(StockpilePayloads.Reach.TYPE, StockpilePayloads.Reach.CODEC,
                        (msg, ctx) -> ctx.enqueueWork(msg::apply))
                .playToServer(StockpilePayloads.Take.TYPE, StockpilePayloads.Take.CODEC,
                        (msg, ctx) -> ctx.enqueueWork(() -> {
                            if (ctx.player() instanceof ServerPlayer sp) StockpileStakes.take(sp, msg);
                        })));
        NeoForge.EVENT_BUS.register(new StockpileWatcher());
    }
}
