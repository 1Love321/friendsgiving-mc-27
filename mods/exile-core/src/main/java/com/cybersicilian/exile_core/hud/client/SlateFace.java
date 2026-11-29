package com.cybersicilian.exile_core.hud.client;

import com.cybersicilian.exile_core.body.client.BodyClient;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Chalk on slate (design bible, the look of a surface: "chalk on slate, carved tallies, brass pointers"). Everything is
 * chalk, rubbed red ochre where it's bad: the limbs are chalk outlines filled with ochre as they're hurt and crossed
 * out when broken; calories are two groups of five tally strokes, eaten ones rubbed faint; secondary readings are
 * chalk lines. Armour is a brass rim, a splint a strip of wood.
 */
final class SlateFace extends HudFace {
    static final int GROUND = 0xFF2C3134, SPECK = 0xFF353B3E, CHALK = 0xFFE8E4D8, FAINT = 0x46E8E4D8;
    static final int OCHRE = 0xFFD06A40, WOOD = 0xFF8B5A2B;
    static final int STROKES = 10;

    @Override
    int ground() { return GROUND; }

    @Override
    void plate(GuiGraphics g, int x, int y, int w, int h, long now) {
        g.fill(x, y, x + w, y + h, GROUND);
        for (int j = 0; j < h; j++) {   // the slate's grain, fixed to the screen so it doesn't crawl
            for (int i = 0; i < w; i++) if (((x + i) * 7 + (y + j) * 13) % 17 == 0) px(g, x + i, y + j, SPECK);
        }
    }

    @Override
    void figure(GuiGraphics g, int x, int y, BodyClient.Readout b, long now) {
        for (int i = 0; i < b.health().length; i++) {
            int[] box = BodyClient.box(i);
            int px = x + box[0], py = y + box[1], w = box[2], h = box[3];
            float hurt = 1 - b.health()[i];
            if (b.armoured(i)) g.fill(px - 1, py - 1, px + w + 1, py + h + 1, Bezel.BRASS);
            if (hurt > 0.02f) g.fill(px, py, px + w, py + h, Bezel.fade(OCHRE, Math.round(40 + 170 * hurt)));
            outline(g, px, py, w, h, CHALK);
            if (b.broken(i)) {
                line(g, px, py, px + w - 1, py + h - 1, OCHRE);
                line(g, px + w - 1, py, px, py + h - 1, OCHRE);
            }
            if (b.bandaged(i)) g.fill(px, py + h / 2 - 1, px + w, py + h / 2 + 1, CHALK);
            if (b.splinted(i)) g.fill(px + w / 2, py - 1, px + w / 2 + 1, py + h + 1, WOOD);
        }
    }

    int ink(HudGauge.Reading r, long now) {
        return r.low() ? Bezel.fade(OCHRE, Math.round(150 + 105 * pulse(now, 900))) : CHALK;
    }

    @Override
    void primary(GuiGraphics g, int x, int y, HudGauge.Reading r, float shown, long now) {
        int ink = ink(r, now);
        glyph(g, x, y + 6, r.glyph(), ink);
        float n = shown * STROKES;
        int whole = (int) n;
        float part = n - whole;
        for (int k = 0; k < STROKES; k++) {
            int group = k / 5, i = k % 5, ox = x + 8 + group * 15;
            boolean lit = k < whole, partial = k == whole && part > 0.05f;
            if (i < 4) {   // an upright stroke, drawn up from the bottom as it fills
                int sx = ox + i * 3;
                int top = partial ? y + 3 + Math.round(11 * (1 - part)) : y + 3;
                if (!lit) g.fill(sx, y + 3, sx + 1, partial ? top : y + 15, FAINT);
                if (lit || partial) g.fill(sx, top, sx + 1, y + 15, ink);
            } else {       // the fifth strikes through the four
                line(g, ox - 2, y + 12, ox + 11, y + 5, lit || partial ? ink : FAINT);
            }
        }
    }

    @Override
    void secondary(GuiGraphics g, int x, int y, HudGauge.Reading r, float shown, long now) {
        int ink = ink(r, now);
        glyph(g, x, y, r.glyph(), ink);
        int n = Math.round(32 * shown);
        for (int i = 0; i < 32; i++) {
            int sx = x + 7 + i;
            if (i < n) {
                if ((i * 5) % 7 != 0) g.fill(sx, y + 1, sx + 1, y + 4, ink);   // chalk skips on the grain
            } else if (i % 2 == 0) {
                px(g, sx, y + 2, FAINT);
            }
        }
        if (r.signal() == HudGauge.Signal.READY) {   // a chalk star at the end: ready
            int sx = x + 7 + n + 2;
            int a = Math.round(140 + 115 * pulse(now, 700));
            g.fill(sx - 1, y + 2, sx + 2, y + 3, Bezel.fade(CHALK, a));
            g.fill(sx, y + 1, sx + 1, y + 4, Bezel.fade(CHALK, a));
        }
    }

    @Override
    void tape(GuiGraphics g, int x, int y, int w, float shown, boolean levelled, int alpha, long now) {
        scale(g, x, y, w, shown, Bezel.fade(CHALK, alpha), Bezel.fade(levelled ? Bezel.BRASS_HI : Bezel.BRASS, alpha));
    }
}
