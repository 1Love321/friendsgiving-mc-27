package com.cybersicilian.exile_core.adrenaline.client;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.adrenaline.Adrenaline;
import com.cybersicilian.exile_core.hud.client.HudGauge;
import com.cybersicilian.exile_core.hud.client.HudPlate;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The Adrenaline meter: a row on the HUD plate ({@code hud/client/HudPlate}), shown only while Adrenaline is on and
 * the meter isn't empty. Full, a glint runs along it (no "press to dodge" line; the key is in Controls).
 */
public final class AdrenalineClient {
    static final ResourceLocation GAUGE = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "adrenaline");
    static final KeyMapping DODGE = new KeyMapping("key.exile_core.adrenaline_dodge", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.exile_core");
    static final int BUILDING = 0xFFC0603A, FULL = 0xFFFFD27A;
    /** Built on first draw, not at mod construction. */
    static final Supplier<ItemStack> ICON = Suppliers.memoize(() -> new ItemStack(Items.BLAZE_POWDER));

    private AdrenalineClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(DODGE));
        HudPlate.gauge(GAUGE, HudPlate.ORDER_ADRENALINE, AdrenalineClient::read);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (DODGE.consumeClick()) {
                Adrenaline.Sync s = Adrenaline.ClientState.get();
                if (Minecraft.getInstance().player != null && s.enabled() && s.level() >= 1.0F) {
                    PacketDistributor.sendToServer(new Adrenaline.Dodge());
                }
            }
        });
    }

    static HudGauge.Reading read(LocalPlayer player, long now) {
        Adrenaline.Sync s = Adrenaline.ClientState.get();
        if (!s.enabled() || s.level() <= 0.0F) return null;
        boolean full = s.level() >= 1.0F;
        return new HudGauge.Reading(s.level(), full ? FULL : BUILDING, ICON.get(),
                full ? HudGauge.Signal.READY : HudGauge.Signal.NONE);
    }
}
