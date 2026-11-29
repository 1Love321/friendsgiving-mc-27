package com.cybersicilian.exile_core.compat.pack.client;

import static com.cybersicilian.exile_core.inventory.InventoryLayout.*;

import com.cybersicilian.exile_core.compat.pack.PackInventoryMenu;
import com.cybersicilian.exile_core.hud.client.Bezel;
import com.cybersicilian.exile_core.inventory.AccessorySlots;
import com.cybersicilian.exile_core.inventory.BodySlots;
import com.cybersicilian.exile_core.inventory.HandGrid;
import com.cybersicilian.exile_core.inventory.client.InventoryControls;
import com.cybersicilian.exile_core.mixin.SlotPositionAccess;
import com.cybersicilian.exile_core.ui.client.BlockedSlot;
import com.cybersicilian.exile_core.ui.client.KitButton;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;

/**
 * The inventory when a Sophisticated backpack is worn ({@link PackInventoryMenu}): the backpack's own screen, its
 * storage on top (scrolled when large), its upgrade column, tabs, sort and search as they are, with a band between the
 * storage and your rows for the body: armour, the player and your own 3x3 grid, laid out as in Exile's inventory. The
 * accessory column stands left of the upgrade column. What you don't have yet is blocked out ({@link BlockedSlot}) and
 * says how it opens when you point at it, as in Exile's own inventory, and the inventory's controls are the same
 * ({@link InventoryControls}: sort right of your rows, below the settings tabs; empty the grid; the work on the result).
 *
 * <p>Sophisticated works out how many storage rows fit from the window's height; {@code StorageScreenBandMixin} takes
 * the band off that height first, so the screen still fits.
 */
public final class PackInventoryScreen extends BackpackScreen {
    /** The band's height: four armour rows and a little room. */
    public static final int BAND = 80;
    /** How far left of Exile's column place the column sits here, clear of Sophisticated's upgrade column. */
    private static final int COLUMN_SHIFT = -26;
    private static final ResourceLocation ARROW = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");

    public PackInventoryScreen(PackInventoryMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    /** Sophisticated's own controls stay; the inventory's join them ({@link InventoryControls}). */
    @Override
    protected void init() {
        super.init();
        addRenderableWidget(InventoryControls.sort(leftPos + imageWidth + 2, topPos + imageHeight - 83));
        PackInventoryMenu m = pack();
        addRenderableWidget(InventoryControls.clearGrid(leftPos + CRAFT_X + HandGrid.SIZE * SLOT - KitButton.SIZE - 1,
                topPos + bandY() + HandGrid.SIZE * SLOT + 1, m, m));
    }

    /** Called from the super constructor too, so never through a field. */
    private PackInventoryMenu pack() { return (PackInventoryMenu) getMenu(); }

    @Override
    protected int getStorageInventoryHeight(int rows) {
        return rows * SLOT + BAND;
    }

    /** The first armour slot's y: just under the storage rows (which end 96 + BAND above the bottom). */
    private int bandY() {
        return imageHeight - 96 - BAND + 5;
    }

    private static int columnPlaceX(int n) { return columnX(n) + COLUMN_SHIFT; }

    @Override
    protected void updateExtraSlotsPositions() {
        PackInventoryMenu m = pack();
        List<Slot> body = m.getExtraSlots();
        int y = bandY();
        place(body.get(0), RESULT_X, y + SLOT);
        for (int i = 0; i < HandGrid.SIZE * HandGrid.SIZE; i++) {
            place(body.get(PackInventoryMenu.CELLS + i), CRAFT_X + (i % HandGrid.SIZE) * SLOT, y + (i / HandGrid.SIZE) * SLOT);
        }
        for (int k = 0; k < BodySlots.ARMOUR_SLOTS; k++) place(body.get(PackInventoryMenu.ARMOUR + k), ARMOR_X, y + k * SLOT);
        place(body.get(PackInventoryMenu.OFFHAND), OFFHAND_X, y + 3 * SLOT);
        for (int k = 0; k < m.accessories(); k++) {
            int n = m.placeOf(k);
            place(body.get(PackInventoryMenu.ACCESSORIES + k), columnPlaceX(n), columnY(n));
        }
    }

    private static void place(Slot slot, int x, int y) {
        ((SlotPositionAccess) slot).exile$setX(x);
        ((SlotPositionAccess) slot).exile$setY(y);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        super.renderBg(g, partial, mouseX, mouseY);
        int x = leftPos, y = topPos, band = bandY();
        List<AccessorySlots.Place> column = pack().column();
        if (!column.isEmpty()) {
            int shown = Math.min(COLUMN_SLOTS, column.size()), cols = (column.size() + COLUMN_SLOTS - 1) / COLUMN_SLOTS;
            int left = x + columnPlaceX((cols - 1) * COLUMN_SLOTS) - 5;
            GuiHelper.renderControlBackground(g, left, y + COLUMN_Y - 5, x + columnPlaceX(0) + 22 - left, shown * SLOT + 8);
            for (int n = 0; n < column.size(); n++) GuiHelper.renderSlotsBackground(g, x + columnPlaceX(n) - 1, y + columnY(n) - 1, 1, 1);
        }
        GuiHelper.renderSlotsBackground(g, x + ARMOR_X - 1, y + band - 1, 1, BodySlots.ARMOUR_SLOTS);
        GuiHelper.renderSlotsBackground(g, x + CRAFT_X - 1, y + band - 1, HandGrid.SIZE, HandGrid.SIZE);
        GuiHelper.renderSlotsBackground(g, x + RESULT_X - 1, y + band + SLOT - 1, 1, 1);
        GuiHelper.renderSlotsBackground(g, x + OFFHAND_X - 1, y + band + 3 * SLOT - 1, 1, 1);
        g.blit(ARROW, x + CRAFT_X + HandGrid.SIZE * SLOT + 1, y + band + SLOT + 2, 135, 29, 16, 13);
        g.fill(x + 26, y + band - 1, x + 75, y + band + 4 * SLOT - 1, Bezel.OUTLINE);   // the kit's backdrop
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 26, y + band - 1, x + 75, y + band + 4 * SLOT - 1, 30,
                0.0625F, mouseX, mouseY, minecraft.player);
        blocked((bx, by, why) -> BlockedSlot.draw(g, x + bx, y + by));
        InventoryControls.workArrow(g, x + CRAFT_X + HandGrid.SIZE * SLOT + 1, y + band + SLOT + 2, pack());
    }

    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        super.renderSlot(g, slot);
        InventoryControls.workVeil(g, slot, pack());
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        List<Component> working = hoveredSlot == null ? null : InventoryControls.workTooltip(hoveredSlot, menu.getCarried(), pack(),
                getTooltipFromContainerItem(hoveredSlot.getItem()));
        if (working != null) g.renderComponentTooltip(font, working, mouseX, mouseY);
        else super.renderTooltip(g, mouseX, mouseY);
    }

    /** What's blocked now, and why: grid cells past your ring, your locked rows, the closed accessory places. */
    private void blocked(Place each) {
        PackInventoryMenu m = pack();
        List<Slot> body = m.getExtraSlots();
        for (int i = 0; i < HandGrid.SIZE * HandGrid.SIZE; i++) {
            Slot cell = body.get(PackInventoryMenu.CELLS + i);
            if (!cell.isActive()) each.at(cell.x, cell.y, "exile_core.inventory.hand_grid");
        }
        int own = m.getNumberOfStorageInventorySlots();
        for (int i = own; i < own + 27; i++) {
            Slot slot = m.getSlot(i);
            if (!slot.isActive()) each.at(slot.x, slot.y, "exile_core.inventory.own_rows");
        }
        List<AccessorySlots.Place> column = m.column();
        for (int n = 0; n < column.size(); n++) {
            if (!column.get(n).open()) each.at(columnPlaceX(n), columnY(n), "exile_core.inventory.accessory_closed");
        }
    }

    @FunctionalInterface
    private interface Place {
        void at(int x, int y, String why);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        Component why = menu.getCarried().isEmpty() ? blockedAt(mouseX - leftPos, mouseY - topPos) : null;
        if (why != null) g.renderTooltip(font, why, mouseX, mouseY);
    }

    @Nullable
    private Component blockedAt(double px, double py) {
        String[] found = new String[1];
        blocked((bx, by, why) -> {
            if (found[0] == null && BlockedSlot.over(bx, by, px, py)) found[0] = why;
        });
        return found[0] == null ? null : Component.translatable(found[0]);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        List<AccessorySlots.Place> column = pack().column();
        int cols = (column.size() + COLUMN_SLOTS - 1) / COLUMN_SLOTS;
        boolean inColumn = cols > 0 && mouseX >= left + columnPlaceX((cols - 1) * COLUMN_SLOTS) - 5 && mouseX < left
                && mouseY >= top && mouseY < top + COLUMN_Y + Math.min(COLUMN_SLOTS, column.size()) * SLOT + 4;
        return !inColumn && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }
}
