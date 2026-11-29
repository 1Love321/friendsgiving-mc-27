package com.cybersicilian.exile_core.compat.client;

import com.cybersicilian.exile_core.inventory.client.InventoryClient;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.client.ICuriosScreen;

/**
 * Curios' own screen gives way to the pack's inventory, which already shows every accessory slot
 * ({@code compat/CuriosAccessories}): Curios' key opens the same inventory, and its toggle button is switched off in
 * {@code pack/config/curios-client.toml}. Only loaded with Curios.
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Opening e) -> {
            if (e.getNewScreen() instanceof ICuriosScreen && InventoryClient.openInstead()) e.setCanceled(true);
        });
    }
}
