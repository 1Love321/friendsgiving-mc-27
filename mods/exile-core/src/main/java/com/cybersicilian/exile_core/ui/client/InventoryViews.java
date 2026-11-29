package com.cybersicilian.exile_core.ui.client;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/**
 * Which screens are the player's own inventory: vanilla's, and any mod's screen that stands in for it (Curios' view
 * with the accessory column, which the pack opens instead). What belongs on the inventory (the Ledger's ribbon, the
 * hand grid's inlay) asks here, so it follows whichever view is open.
 */
public final class InventoryViews {
    private static final List<Predicate<Screen>> VIEWS = new CopyOnWriteArrayList<>(List.of(s -> s instanceof InventoryScreen));

    private InventoryViews() {}

    /** Adds a screen that stands in for the inventory. Client side; call it during client setup. */
    public static void register(Predicate<Screen> view) { VIEWS.add(view); }

    /** The screen as an inventory view, or null when it isn't one. */
    public static AbstractContainerScreen<?> of(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> s)) return null;
        for (Predicate<Screen> view : VIEWS) if (view.test(s)) return s;
        return null;
    }
}
