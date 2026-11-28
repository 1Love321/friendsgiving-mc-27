package com.cybersicilian.exile_core.alchemy.client;

import com.cybersicilian.exile_core.alchemy.AlchemistCauldronBlockEntity;
import com.cybersicilian.exile_core.alchemy.CauldronView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Draws the brew map on the cauldron's liquid surface (Alchemy tab: "Its surface shows the brew map. A marker (a
 * floating bubble) starts at the centre"). No screen: the base's colour, fog beyond the cleared rings, curdle patches,
 * effect nodes by kind, the queued path (from Alchemy 10) and the bobbing marker. North on the map is north in the
 * world.
 */
public class CauldronMapRenderer implements BlockEntityRenderer<AlchemistCauldronBlockEntity> {
    private static final float SURFACE = 14f / 16f;
    private static final float HALF = 6f / 16f;
    private static final float LAYER = 0.0015f;
    private static final int SEGMENTS = 32;

    @Override
    public void render(AlchemistCauldronBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        CauldronView v = be.view();
        if (!v.liquid()) return;
        VertexConsumer vc = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        float s = HALF / v.outer();
        float y = SURFACE;

        disc(vc, m, 0, 0, v.outer() * s, y, v.sludge() ? 0xE04A5A2A : baseColour(v.base()));
        y += LAYER;
        if (!v.sludge()) {
            // fog over the inner rings not yet cleared, and the far regions whose reagent is unknown
            annulus(vc, m, v.clear() * s, v.inner() * s, 0, 360, y, 0xE6B8C0C0);
            for (int b = 0; b < 360; b += 6) {
                if (!farVisible(v.far(), b + 3)) annulus(vc, m, v.inner() * s, v.outer() * s, b, b + 6, y, 0xE6A8B0B4);
            }
            y += LAYER;
            int[] c = v.curdles();
            for (int i = 0; i + 2 < c.length; i += 3) disc(vc, m, c[i] / 100f * s, c[i + 1] / 100f * s, c[i + 2] / 100f * s, y, 0xF0201810);
            y += LAYER;
            int[] n = v.nodes();
            long t = be.getLevel() == null ? 0 : be.getLevel().getGameTime();
            for (int i = 0; i + 4 < n.length; i += 5) {
                int colour = switch (n[i + 4]) {
                    case 1 -> 0xE0FFFFFF;
                    case 2 -> (t / 4) % 2 == 0 ? 0xE0FF9020 : 0xE0FFC060;
                    default -> kindColour(n[i + 3]);
                };
                disc(vc, m, n[i] / 100f * s, n[i + 1] / 100f * s, n[i + 2] / 100f * s, y, colour);
            }
            y += LAYER;
            int[] p = v.path();
            float px = v.markerX() * s, pz = v.markerY() * s;
            for (int i = 0; i + 1 < p.length; i += 2) {
                float qx = p[i] / 100f * s, qz = p[i + 1] / 100f * s;
                segment(vc, m, px, pz, qx, qz, 0.004f, y, 0xC0FFFFFF);
                px = qx;
                pz = qz;
            }
        }
        y += LAYER;
        float bob = be.getLevel() == null ? 0 : Mth.sin((be.getLevel().getGameTime() + partialTick) * 0.2f) * 0.003f;
        disc(vc, m, v.markerX() * s, v.markerY() * s, 0.028f, y + bob, 0xF8F8FFFF);
    }

    private static boolean farVisible(int[] far, int bearing) {
        for (int i = 0; i + 1 < far.length; i += 2) {
            int a = far[i], b = far[i + 1];
            if (a <= b ? bearing >= a && bearing < b : bearing >= a || bearing < b) return true;
        }
        return false;
    }

    private static int baseColour(String base) {
        return switch (base) {
            case "tincture" -> 0xE0B07A30;
            case "oil" -> 0xE08A7A20;
            case "resonant" -> 0xE09AD0FF;
            default -> 0xE02A5FA8;
        };
    }

    private static int kindColour(int ordinal) {
        return switch (ordinal) {
            case 0 -> 0xC0D04040; // flask
            case 2 -> 0xC0E0A030; // coating
            default -> 0xC040C0A0; // draught
        };
    }

    /** Map (east, north) to block-local (x, z): north is -z. */
    private static void vertex(VertexConsumer vc, Matrix4f m, float mx, float mn, float y, int argb) {
        vc.addVertex(m, 0.5f + mx, y, 0.5f - mn).setColor((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >>> 24) & 0xFF);
    }

    private static void disc(VertexConsumer vc, Matrix4f m, float cx, float cn, float r, float y, int argb) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / SEGMENTS, a1 = Math.PI * 2 * (i + 1) / SEGMENTS;
            vertex(vc, m, cx, cn, y, argb);
            vertex(vc, m, cx + (float) Math.sin(a1) * r, cn + (float) Math.cos(a1) * r, y, argb);
            vertex(vc, m, cx + (float) Math.sin(a0) * r, cn + (float) Math.cos(a0) * r, y, argb);
            vertex(vc, m, cx, cn, y, argb);
        }
    }

    /** A ring between two radii, between two bearings (degrees clockwise from north). */
    private static void annulus(VertexConsumer vc, Matrix4f m, float r0, float r1, float fromDeg, float toDeg, float y, int argb) {
        if (r1 <= r0) return;
        int steps = Math.max(1, Math.round((toDeg - fromDeg) / 6f));
        for (int i = 0; i < steps; i++) {
            double a0 = Math.toRadians(fromDeg + (toDeg - fromDeg) * i / steps);
            double a1 = Math.toRadians(fromDeg + (toDeg - fromDeg) * (i + 1) / steps);
            float s0 = (float) Math.sin(a0), c0 = (float) Math.cos(a0), s1 = (float) Math.sin(a1), c1 = (float) Math.cos(a1);
            vertex(vc, m, s0 * r0, c0 * r0, y, argb);
            vertex(vc, m, s0 * r1, c0 * r1, y, argb);
            vertex(vc, m, s1 * r1, c1 * r1, y, argb);
            vertex(vc, m, s1 * r0, c1 * r0, y, argb);
        }
    }

    private static void segment(VertexConsumer vc, Matrix4f m, float ax, float an, float bx, float bn, float w, float y, int argb) {
        float dx = bx - ax, dn = bn - an;
        float len = (float) Math.sqrt(dx * dx + dn * dn);
        if (len < 1e-5f) return;
        float ox = -dn / len * w, on = dx / len * w;
        vertex(vc, m, ax + ox, an + on, y, argb);
        vertex(vc, m, bx + ox, bn + on, y, argb);
        vertex(vc, m, bx - ox, bn - on, y, argb);
        vertex(vc, m, ax - ox, an - on, y, argb);
    }
}
