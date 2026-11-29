package com.cybersicilian.exile_core.inventory.client;

import com.cybersicilian.exile_core.hud.client.Bezel;
import com.cybersicilian.exile_core.hud.client.HudGlyph;
import com.cybersicilian.exile_core.inventory.ExileInventory;
import com.cybersicilian.exile_core.ui.client.KitButton;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The inventory's own controls, the same on every inventory screen (Exile's, and a worn backpack's): sort your open
 * rows, return your own grid's things to your rows, and the work line under your grid's arrow. Each control is a
 * {@link KitButton}, a brass stud with an engraved mark, named by its tooltip.
 */
public final class InventoryControls {
    /** The strip right of the panel the sort control takes; what pins beside the inventory starts past it. */
    public static final int STRIP = KitButton.SIZE + 3;
    private static final int LINE_W = 16;

    private InventoryControls() {}

    /** Sorts your open rows on the server (locked rows and the hotbar stay as they are). */
    public static KitButton sort(int x, int y) {
        return new KitButton(x, y, HudGlyph.SORT, Component.translatable("exile_core.inventory.sort"),
                () -> PacketDistributor.sendToServer(new ExileInventory.Sort()));
    }

    /** Shift-clicks each of your own grid's filled cells, so its things go back to your rows. */
    public static KitButton clearGrid(int x, int y, AbstractContainerMenu menu, Supplier<List<Slot>> cells) {
        return new KitButton(x, y, HudGlyph.EMPTY_GRID, Component.translatable("exile_core.inventory.clear_grid"), () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gameMode == null || mc.player == null) return;
            for (Slot cell : cells.get()) {
                if (cell.hasItem()) mc.gameMode.handleInventoryMouseClick(menu.containerId, cell.index, 0, ClickType.QUICK_MOVE, mc.player);
            }
        });
    }

    /** The work on your own grid's result: a brass line filling under the arrow at x, y (screen pixels). */
    public static void craftLine(GuiGraphics g, int x, int y, boolean working, float progress) {
        if (!working) return;
        g.fill(x, y, x + LINE_W, y + 2, Bezel.OUTLINE);
        g.fill(x, y, x + Math.round(LINE_W * progress), y + 2, progress >= 1 ? Bezel.BRASS_HI : Bezel.BRASS);
    }
}
