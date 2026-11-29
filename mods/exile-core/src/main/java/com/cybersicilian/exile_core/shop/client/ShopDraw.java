package com.cybersicilian.exile_core.shop.client;

import com.cybersicilian.exile.rules.Coins;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

/** Drawing for the shop window: vanilla-style panels and slots, and prices in coloured coin units. */
final class ShopDraw {
    static final int PANEL = 0xFFC6C6C6, LIGHT = 0xFFFFFFFF, SHADE = 0xFF555555, EDGE = 0xFF000000;
    static final int SLOT = 0xFF8B8B8B, SLOT_DARK = 0xFF373737;
    static final int HOVER = 0xFFB4B4B4, WANTED = 0xFF7FA36B, SOLD_OUT = 0xFF6E5252;
    static final int TEXT = 0xFF404040;
    /** Platinum, gold, silver, copper, largest first. */
    static final int[] COIN_COLORS = {0xFFB9E6F0, 0xFFF2C94C, 0xFFD8DCE2, 0xFFE0894A};
    static final String[] COIN_LETTERS = {"p", "g", "s", "c"};

    private ShopDraw() {}

    /** One run of a tile's price label: text in a colour, or a small item icon. */
    record Piece(String text, int color, ItemStack icon) {
        static Piece text(String t, int color) { return new Piece(t, color, ItemStack.EMPTY); }

        static Piece icon(ItemStack s) { return new Piece("", 0, s); }

        int width(Font f) { return icon.isEmpty() ? f.width(text) : 9; }
    }

    /** The window: grey with a light top-left and dark bottom-right bevel, like vanilla's inventory. */
    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, EDGE);
        g.fill(x, y + 1, x + w, y + h - 1, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL);
        g.fill(x + 1, y + 1, x + w - 2, y + 3, LIGHT);
        g.fill(x + 1, y + 1, x + 3, y + h - 2, LIGHT);
        g.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, SHADE);
        g.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, SHADE);
    }

    /** A sunken slot: dark top-left edge, white bottom-right edge, {@code fill} inside. */
    static void slot(GuiGraphics g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, SLOT_DARK);
        g.fill(x + 1, y + 1, x + w, y + h, LIGHT);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** The largest {@code parts} coin units of an amount, as label pieces: "1g 20s". */
    static List<Piece> coins(long copper, int parts) {
        List<Piece> out = new ArrayList<>();
        long[] n = units(copper);
        for (int i = 0; i < 4 && out.size() < parts; i++) {
            if (n[i] > 0 || (i == 3 && out.isEmpty())) out.add(Piece.text(n[i] + COIN_LETTERS[i], COIN_COLORS[i]));
        }
        return out;
    }

    /** An exact amount as coloured text for a tooltip: "1g 20s 5c". */
    static MutableComponent coinText(long copper) {
        MutableComponent c = Component.empty();
        long[] n = units(copper);
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            if (n[i] == 0 && !(i == 3 && !any)) continue;
            if (any) c.append(" ");
            c.append(Component.literal(n[i] + COIN_LETTERS[i]).withStyle(Style.EMPTY.withColor(COIN_COLORS[i] & 0xFFFFFF)));
            any = true;
        }
        return c;
    }

    /** Draws pieces centred on {@code cx}, shrunk to fit {@code maxW} when they're too wide. */
    static void pieces(GuiGraphics g, Font f, List<Piece> ps, int cx, int y, int maxW) {
        if (ps.isEmpty()) return;
        int w = -1;
        for (Piece p : ps) w += p.width(f) + 1;
        float scale = Math.min(1F, maxW / (float) w);
        g.pose().pushPose();
        g.pose().translate(cx - w * scale / 2F, y + (1 - scale) * 4F, 0);
        g.pose().scale(scale, scale, 1F);
        int x = 0;
        for (Piece p : ps) {
            if (p.icon.isEmpty()) {
                g.drawString(f, p.text, x, 0, p.color, true);
            } else {
                g.pose().pushPose();
                g.pose().translate(x, -0.5F, 0);
                g.pose().scale(0.5625F, 0.5625F, 1F);
                g.renderFakeItem(p.icon, 0, 0);
                g.pose().popPose();
            }
            x += p.width(f) + 1;
        }
        g.pose().popPose();
    }

    private static long[] units(long copper) {
        Coins.Purse p = Coins.split(copper);
        return new long[] {p.platinum(), p.gold(), p.silver(), p.copper()};
    }
}
