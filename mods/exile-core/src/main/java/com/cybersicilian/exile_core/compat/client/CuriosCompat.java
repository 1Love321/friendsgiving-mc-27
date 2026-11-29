package com.cybersicilian.exile_core.compat.client;

import com.cybersicilian.exile_core.ui.client.InventoryViews;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.client.ICuriosScreen;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

/**
 * Accessories in the inventory you open, not one more button away (fewer clicks): opening the vanilla inventory opens
 * Curios' view of it instead, the same inventory with the accessory column beside it, and that view counts as the
 * inventory for the ribbon, the hand grid and the locks ({@link InventoryViews}). Curios' own toggle back to the
 * vanilla screen is switched off in {@code pack/config/curios-client.toml}. Creative keeps its own screen.
 *
 * <p>Only loaded with Curios (9.6.1, the pack's pin); the only class here that names Curios.
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static void init() {
        InventoryViews.register(s -> s instanceof ICuriosScreen);
        NeoForge.EVENT_BUS.addListener(CuriosCompat::open);
    }

    private static void open(ScreenEvent.Opening e) {
        if (!(e.getNewScreen() instanceof InventoryScreen)) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isCreative() || player.isSpectator() || player.connection == null) return;
        e.setCanceled(true);   // the server opens Curios' menu and sends its screen back
        PacketDistributor.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY));
    }
}
