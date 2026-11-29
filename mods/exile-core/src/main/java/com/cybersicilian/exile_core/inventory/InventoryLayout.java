package com.cybersicilian.exile_core.inventory;

/**
 * Where everything sits in the inventory, in the texture's pixels (slot positions are a slot's top-left item pixel,
 * one inside its well). The top is vanilla's (armour, the player, the hand grid, the offhand); below it the worn
 * pack's four rows, then your own row and the hotbar, so all 54 carried slots show at once. The accessory column
 * stands left of the panel. {@code tools/gui/kit_textures.py} draws the texture to these numbers.
 */
public final class InventoryLayout {
    public static final int WIDTH = 176, HEIGHT = 206;
    public static final int SLOT = 18, LEFT = 8;
    public static final int ARMOR_X = 8, ARMOR_Y = 8;
    public static final int OFFHAND_X = 77, OFFHAND_Y = 62;
    /** The hand grid's 2x2: only the top-left cell is your own grid (CraftGrid's ring 1); the rest show blocked. */
    public static final int CRAFT_X = 98, CRAFT_Y = 18, RESULT_X = 154, RESULT_Y = 28;
    /** The pack's top row; rows open from the bottom (nearest your own row) up. */
    public static final int PACK_Y = 84, PACK_ROWS = 4;
    public static final int OWN_Y = 160, HOTBAR_Y = 182;
    /** The accessory column: its first slot, and how many fit before the next column starts to its left. */
    public static final int COLUMN_X = -21, COLUMN_Y = 8, COLUMN_SLOTS = 10, COLUMN_STEP = 22;

    private InventoryLayout() {}

    /** The y of pack slot {@code i} (0 is the bottom row's left slot). */
    public static int packY(int i) {
        return PACK_Y + (PACK_ROWS - 1 - i / 9) * SLOT;
    }

    public static int packX(int i) {
        return LEFT + (i % 9) * SLOT;
    }

    /** The x, y of the accessory column's place {@code n}. */
    public static int columnX(int n) {
        return COLUMN_X - (n / COLUMN_SLOTS) * COLUMN_STEP;
    }

    public static int columnY(int n) {
        return COLUMN_Y + (n % COLUMN_SLOTS) * SLOT;
    }
}
