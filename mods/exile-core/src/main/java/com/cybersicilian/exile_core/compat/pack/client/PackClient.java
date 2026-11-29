package com.cybersicilian.exile_core.compat.pack.client;

import com.cybersicilian.exile_core.compat.pack.PackHosting;
import com.cybersicilian.exile_core.compat.pack.PackInventoryMenu;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

/** The client side of a worn backpack hosting the inventory: its screen. Loaded only with Sophisticated Backpacks. */
public final class PackClient {
    private PackClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterMenuScreensEvent e) -> e.<BackpackContainer, PackInventoryScreen>register(PackHosting.MENU.get(),
                (menu, inv, title) -> new PackInventoryScreen((PackInventoryMenu) menu, inv, title)));
    }
}
