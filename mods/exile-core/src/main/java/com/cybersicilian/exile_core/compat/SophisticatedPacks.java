package com.cybersicilian.exile_core.compat;

import com.cybersicilian.exile_core.inventory.PackRows;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;

/**
 * Sophisticated Backpacks (3.26.23) as packs: a worn backpack's own storage is the inventory's pack rows
 * ({@link PackRows}), so its slots show and fill in the inventory, and its tier sets how many rows open. The only class
 * that names Sophisticated; loaded only with it.
 */
public final class SophisticatedPacks {
    private SophisticatedPacks() {}

    public static void init() {
        PackRows.backend(stack -> stack.getItem() instanceof BackpackItem
                ? BackpackWrapper.fromStack(stack).getInventoryHandler() : null);
    }
}
