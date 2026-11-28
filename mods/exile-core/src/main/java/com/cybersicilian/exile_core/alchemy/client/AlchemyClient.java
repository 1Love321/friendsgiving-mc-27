package com.cybersicilian.exile_core.alchemy.client;

import com.cybersicilian.exile_core.alchemy.AlchemyComponents;
import com.cybersicilian.exile_core.alchemy.AlchemyRegistry;
import com.cybersicilian.exile_core.alchemy.BrewItem;
import com.cybersicilian.exile_core.alchemy.MortarItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client side of alchemy: the map drawn on the cauldron's liquid, vial tints, and tooltips for ground and coated items. */
public final class AlchemyClient {
    private AlchemyClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                e.registerBlockEntityRenderer(AlchemyRegistry.CAULDRON_BE.get(), ctx -> new CauldronMapRenderer()));
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(
                (stack, tint) -> tint == 1 ? BrewItem.tint(stack) : 0xFFFFFFFF,
                AlchemyRegistry.FLASK.get(), AlchemyRegistry.DRAUGHT.get(), AlchemyRegistry.COATING_VIAL.get()));
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            MortarItem.groundTooltip(e.getItemStack(), e.getToolTip());
            AlchemyComponents.Coating c = e.getItemStack().get(AlchemyRegistry.COATING.get());
            if (c != null) {
                e.getToolTip().add(Component.translatable("exile_core.alchemy.coated",
                        Component.translatable("exile_core.alchemy.effect." + c.effect()), c.hits(), c.maxHits())
                        .withStyle(ChatFormatting.GOLD));
            }
        });
    }
}
