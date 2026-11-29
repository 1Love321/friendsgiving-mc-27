package com.cybersicilian.exile_core.inventory.client;

import static com.cybersicilian.exile_core.inventory.InventoryLayout.*;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.inventory.AccessorySlots;
import com.cybersicilian.exile_core.inventory.ExileInventoryMenu;
import com.cybersicilian.exile_core.inventory.PackRows;
import com.cybersicilian.exile_core.ui.client.BlockedSlot;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * The inventory ({@link ExileInventoryMenu}): vanilla's top half, then all 54 carried slots, the worn pack's rows above
 * your own; the accessory column on the left. What you don't have yet stays in place, blocked out
 * ({@link BlockedSlot}), and says how it opens when you point at it.
 */
public final class ExileInventoryScreen extends AbstractContainerScreen<ExileInventoryMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "textures/gui/container/inventory.png");
    /** The column's pieces in the texture, right of the panel: its top, one slot's band, its bottom. */
    private static final int COLUMN_U = 176, COLUMN_W = 32, CAP = 7, COLUMN_INSET = 8;
    /** Your own grid's cells past the first (CraftGrid's ring 1 is one cell). */
    private static final int[][] HAND_BLOCKED = {{CRAFT_X + SLOT, CRAFT_Y}, {CRAFT_X, CRAFT_Y + SLOT}, {CRAFT_X + SLOT, CRAFT_Y + SLOT}};

    public ExileInventoryScreen(ExileInventoryMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = WIDTH;
        imageHeight = HEIGHT;
        titleLabelX = 97;
        titleLabelY = 6;
    }

    private int columns() {
        return (menu.column().size() + COLUMN_SLOTS - 1) / COLUMN_SLOTS;
    }

    @Override
    protected void init() {
        super.init();
        int extra = columns() == 0 ? 0 : COLUMN_INSET - columnX((columns() - 1) * COLUMN_SLOTS);
        leftPos = (width - imageWidth - extra) / 2 + extra;   // the panel and its column, centred together
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        List<AccessorySlots.Place> column = menu.column();
        for (int c = 0; c < columns(); c++) {   // under the panel, so it tucks beneath the brass edge
            int n = Math.min(COLUMN_SLOTS, column.size() - c * COLUMN_SLOTS), cx = x + columnX(c * COLUMN_SLOTS) - COLUMN_INSET;
            g.blit(TEXTURE, cx, y, COLUMN_U, 0, COLUMN_W, CAP);
            for (int k = 0; k < n; k++) g.blit(TEXTURE, cx, y + CAP + k * SLOT, COLUMN_U, CAP, COLUMN_W, SLOT);
            g.blit(TEXTURE, cx, y + CAP + n * SLOT, COLUMN_U, CAP + SLOT, COLUMN_W, CAP);
        }
        g.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 26, y + 8, x + 75, y + 78, 30, 0.0625F, mouseX, mouseY,
                minecraft.player);
        for (int i = menu.packSize(); i < PackRows.MAX; i++) BlockedSlot.draw(g, x + packX(i), y + packY(i));
        for (int[] cell : HAND_BLOCKED) BlockedSlot.draw(g, x + cell[0], y + cell[1]);
        for (int n = 0; n < column.size(); n++) {
            if (!column.get(n).open()) BlockedSlot.draw(g, x + columnX(n), y + columnY(n));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        Component why = menu.getCarried().isEmpty() ? blockedAt(mouseX - leftPos, mouseY - topPos) : null;
        if (why != null) g.renderTooltip(font, why, mouseX, mouseY);
        else renderTooltip(g, mouseX, mouseY);
    }

    /** What opens the blocked slot under the point, or null. */
    @Nullable
    private Component blockedAt(double px, double py) {
        for (int i = menu.packSize(); i < PackRows.MAX; i++) {
            if (BlockedSlot.over(packX(i), packY(i), px, py)) {
                return Component.translatable(menu.packSize() == 0 ? "exile_core.inventory.pack_none" : "exile_core.inventory.pack_more");
            }
        }
        for (int[] cell : HAND_BLOCKED) {
            if (BlockedSlot.over(cell[0], cell[1], px, py)) return Component.translatable("exile_core.inventory.hand_grid");
        }
        List<AccessorySlots.Place> column = menu.column();
        for (int n = 0; n < column.size(); n++) {
            if (!column.get(n).open() && BlockedSlot.over(columnX(n), columnY(n), px, py)) {
                return Component.translatable("exile_core.inventory.accessory_closed");
            }
        }
        return null;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        boolean inColumn = columns() > 0 && mouseX >= left + columnX((columns() - 1) * COLUMN_SLOTS) - COLUMN_INSET
                && mouseX < left && mouseY >= top && mouseY < top + CAP * 2 + Math.min(COLUMN_SLOTS, menu.column().size()) * SLOT;
        return !inColumn && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }
}
