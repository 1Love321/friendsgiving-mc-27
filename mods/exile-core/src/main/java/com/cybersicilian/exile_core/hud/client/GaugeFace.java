package com.cybersicilian.exile_core.hud.client;

import com.cybersicilian.exile_core.body.client.BodyClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Dial glass (design bible, the look of a surface: "dials, gauges, sight glasses"). A cream dial face under glass:
 * the limbs are an enamel plaque tinted by health, calories a half-moon dial whose needle falls toward a red zone,
 * and secondary readings are sight glasses showing their liquid. Armour is a steel rim on the plaque.
 */
final class GaugeFace extends HudFace {
    static final int GROUND = 0xFFE2D9BF, EDGE = 0xFFCFC3A2, INK = 0xFF2A2018, RED = 0xFFB0281E, GLASS = 0xFFF1ECDD;
    static final int STEEL = 0xFF9AA2AA, BROKEN = 0xFF401010, BANDAGE = 0xFFF0F0E8, WOOD = 0xFF8B5A2B;
    /** The dial: centre (relative to the primary's x, y) and radius; the red zone is the lowest fifth. */
    static final int CX = 23, CY = 15, R = 14;
    static final float RED_ZONE = 0.2f;
    /** Dial pixels worked out once: the rim, and the red zone just inside it, as {dx, dy} from the centre. */
    static final int[][] RIM, REDS, TICKS;

    static {
        List<int[]> rim = new ArrayList<>(), reds = new ArrayList<>(), ticks = new ArrayList<>();
        for (int dy = -R - 1; dy <= 0; dy++) {
            for (int dx = -R - 1; dx <= R + 1; dx++) {
                double d = Math.hypot(dx, dy);
                if (d > R + 0.4) continue;
                double share = 1 - Math.atan2(-dy, dx) / Math.PI;   // 0 at the left end, 1 at the right
                if (d > R - 1.1) rim.add(new int[] {dx, dy});
                else if (d > R - 3.2 && share < RED_ZONE) reds.add(new int[] {dx, dy});
            }
        }
        for (int t = 0; t <= 10; t++) {
            double a = Math.PI * (1 - t / 10.0);
            for (int rr = R - 2; rr >= (t % 5 == 0 ? R - 4 : R - 3); rr--) {
                ticks.add(new int[] {(int) Math.round(rr * Math.cos(a)), (int) -Math.round(rr * Math.sin(a))});
            }
        }
        RIM = rim.toArray(int[][]::new);
        REDS = reds.toArray(int[][]::new);
        TICKS = ticks.toArray(int[][]::new);
    }

    @Override
    int ground() { return GROUND; }

    @Override
    void plate(GuiGraphics g, int x, int y, int w, int h, long now) {
        g.fill(x, y, x + w, y + h, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, GROUND);
    }

    @Override
    void figure(GuiGraphics g, int x, int y, BodyClient.Readout b, long now) {
        for (int i = 0; i < b.health().length; i++) {
            int[] box = BodyClient.box(i);
            int px = x + box[0], py = y + box[1], w = box[2], h = box[3];
            g.fill(px - 1, py - 1, px + w + 1, py + h + 1, b.armoured(i) ? STEEL : INK);
            g.fill(px, py, px + w, py + h, b.broken(i) ? BROKEN : BodyClient.tint(b.health()[i]));
            if (b.bandaged(i)) g.fill(px, py + h / 2 - 1, px + w, py + h / 2 + 1, BANDAGE);
            if (b.splinted(i)) g.fill(px + w / 2, py, px + w / 2 + 1, py + h, WOOD);
        }
    }

    @Override
    void primary(GuiGraphics g, int x, int y, HudGauge.Reading r, float shown, long now) {
        int cx = x + CX, cy = y + CY;
        glyph(g, x, y + 9, r.glyph(), r.low() ? RED : INK);
        for (int[] p : REDS) px(g, cx + p[0], cy + p[1], RED);
        for (int[] p : RIM) px(g, cx + p[0], cy + p[1], INK);
        for (int[] p : TICKS) px(g, cx + p[0], cy + p[1], INK);
        double a = Math.PI * (1 - shown);
        int nx = cx + (int) Math.round((R - 2) * Math.cos(a)), ny = cy - (int) Math.round((R - 2) * Math.sin(a));
        line(g, cx, cy, nx, ny, shown < RED_ZONE ? RED : INK);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 1, Bezel.BRASS);   // the pivot
        px(g, cx - 1, cy - 1, r.signal() == HudGauge.Signal.READY ? 0xFFFFFFFF : Bezel.BRASS_HI);
    }

    @Override
    void secondary(GuiGraphics g, int x, int y, HudGauge.Reading r, float shown, long now) {
        glyph(g, x, y, r.glyph(), r.low() ? RED : INK);
        int bx = x + 7;
        g.fill(bx, y, bx + 32, y + 5, INK);
        g.fill(bx + 1, y + 1, bx + 31, y + 4, GLASS);
        int n = Math.round(30 * shown);
        if (n > 0) {
            int liquid = r.low() ? Bezel.mix(r.colour(), RED, pulse(now, 900)) : r.colour();
            g.fill(bx + 1, y + 1, bx + 1 + n, y + 4, liquid);
            g.fill(bx + 1, y + 1, bx + 1 + n, y + 2, Bezel.mix(liquid, 0xFFFFFF, 0.35f));
        }
        g.fill(bx - 1, y, bx + 1, y + 5, Bezel.BRASS);           // the glass's brass end caps
        g.fill(bx + 31, y, bx + 33, y + 5, Bezel.BRASS);
        if (r.signal() == HudGauge.Signal.READY) {               // light runs along the full glass
            int at = (int) ((now / 20) % 40) - 5;
            if (at >= 0 && at < 28) g.fill(bx + 1 + at, y + 1, bx + 4 + at, y + 2, 0xC8FFFFFF);
        }
    }

    @Override
    void tape(GuiGraphics g, int x, int y, int w, float shown, boolean levelled, int alpha, long now) {
        scale(g, x, y, w, shown, Bezel.fade(INK, alpha), Bezel.fade(levelled ? Bezel.BRASS_HI : Bezel.BRASS, alpha));
    }

    @Override
    void overlay(GuiGraphics g, int x, int y, int w, int h, long now) {
        for (int i = 0; i < 10; i++) line(g, x + w - 3 - i, y + 1, x + w - 2, y + 2 + i, 0x1CFFFFFF);   // glare on the glass
    }
}
