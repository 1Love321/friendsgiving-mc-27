package com.cybersicilian.exile_core.hud.client;

import com.cybersicilian.exile_core.ExileCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The UI kit's brass bezel and bars, drawn in code until the pack resource pack's art lands (#32). Design bible:
 * every interface sits in a brass bezel; panels are dark parchment with brass trim and rivets. Any screen or HUD
 * piece draws its frame here, so the art swaps in one place: {@link #plate} uses the {@code exile_core:hud/plate}
 * GUI sprite (nine-sliced through its {@code .mcmeta}) as soon as a resource pack provides it.
 *
 * <p>Drawn for GUI scale 3: every edge is a whole GUI pixel. A plate's content starts {@link #INSET} in from its edge.
 */
public final class Bezel {
    public static final int OUTLINE = 0xFF1E120A, BRASS = 0xFFB8913E, BRASS_DARK = 0xFF7A5A22, BRASS_HI = 0xFFE8CC80;
    public static final int FILL = 0xE0261C12, TRACK = 0xFF140E08, TRACK_EDGE = 0xFF3A2C1C;
    /** Outline, two pixels of brass, one of shadow. */
    public static final int INSET = 4;
    static final ResourceLocation PLATE_SPRITE = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "hud/plate");

    private Bezel() {}

    /** A brass-framed dark parchment plate, {@code w} by {@code h} GUI pixels, rivets in the corners. */
    public static void plate(GuiGraphics g, int x, int y, int w, int h) {
        if (hasSprite(PLATE_SPRITE)) {
            g.blitSprite(PLATE_SPRITE, x, y, w, h);
            return;
        }
        g.fill(x, y, x + w, y + h, OUTLINE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, BRASS_DARK);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, BRASS);          // light from the top left
        g.fill(x + 1, y + 1, x + 2, y + h - 1, BRASS);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, OUTLINE);    // the shadow inside the frame
        g.fill(x + INSET, y + INSET, x + w - INSET, y + h - INSET, FILL);
        rivet(g, x + 1, y + 1);
        rivet(g, x + w - 3, y + 1);
        rivet(g, x + 1, y + h - 3);
        rivet(g, x + w - 3, y + h - 3);
    }

    static void rivet(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 2, y + 2, OUTLINE);
        g.fill(x, y, x + 1, y + 1, BRASS_HI);
    }

    /**
     * A recessed bar: a dark track with a lit edge, filled from the left to {@code fraction} in {@code colour}, the
     * fill's top row a shade lighter so it reads as glass over liquid. {@code alpha} scales the whole bar (0..255).
     */
    public static void bar(GuiGraphics g, int x, int y, int w, int h, float fraction, int colour, int track, int alpha) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, fade(TRACK_EDGE, alpha));
        g.fill(x, y, x + w, y + h, fade(track, alpha));
        int fill = Math.round(w * Mth.clamp(fraction, 0f, 1f));
        if (fill <= 0) return;
        g.fill(x, y, x + fill, y + h, fade(colour, alpha));
        if (h > 2) g.fill(x, y, x + fill, y + 1, fade(lighten(colour), alpha));
    }

    /** Scales an ARGB colour's alpha by {@code alpha}/255. */
    public static int fade(int argb, int alpha) {
        int a = (argb >>> 24) * Mth.clamp(alpha, 0, 255) / 255;
        return a << 24 | (argb & 0xFFFFFF);
    }

    static int lighten(int argb) {
        int r = Math.min(255, (argb >> 16 & 0xFF) + 40), gr = Math.min(255, (argb >> 8 & 0xFF) + 40), b = Math.min(255, (argb & 0xFF) + 40);
        return argb & 0xFF000000 | r << 16 | gr << 8 | b;
    }

    /** Mixes two RGB colours, {@code t} of the way from {@code a} to {@code b}; the result is opaque. */
    public static int mix(int a, int b, float t) {
        t = Mth.clamp(t, 0f, 1f);
        int r = Math.round(Mth.lerp(t, a >> 16 & 0xFF, b >> 16 & 0xFF));
        int gr = Math.round(Mth.lerp(t, a >> 8 & 0xFF, b >> 8 & 0xFF));
        int bl = Math.round(Mth.lerp(t, a & 0xFF, b & 0xFF));
        return 0xFF000000 | r << 16 | gr << 8 | bl;
    }

    /** Whether the GUI atlas has this sprite (a resource pack may add art the code draws a stand-in for). */
    public static boolean hasSprite(ResourceLocation id) {
        return !Minecraft.getInstance().getGuiSprites().getSprite(id).contents().name()
                .equals(MissingTextureAtlasSprite.getLocation());
    }
}
