package com.cybersicilian.exile_core.body.client;

import com.cybersicilian.exile.rules.body.BodyPart;
import com.cybersicilian.exile.rules.body.Sickness;
import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.body.BodyClientState;
import com.cybersicilian.exile_core.body.BodySync;
import com.cybersicilian.exile_core.hud.client.Bezel;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The body on the HUD (Design tab: The UI kit, HUD; The body). The HUD plate ({@code hud/client/HudPlate}) draws
 * {@link #figure} and {@link #sickness}; this class's own layer only darkens the edges of the view while the head is
 * hurt. No screen: the Ledger's Body page names parts, sicknesses and cures.
 *
 * <p>The figure always shows, since it replaces the hearts. Each part is tinted by its health in the kit's palette
 * (sage when well, ochre at half, rust near zero); a broken part is dark with a red edge; a bandage is a pale band and
 * a splint a brown bar. Worn armour rims the parts it covers in steel, which replaces the vanilla armour bar.
 * Without First Aid (no part health) every part shows the player's overall health.
 */
public final class BodyClient {
    static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "body");
    private static final int OUTLINE = Bezel.OUTLINE, STEEL = 0xFFA8B0B8, BROKEN_EDGE = 0xFFB01010, BROKEN = 0xFF401010;
    static final int SAGE = 0x7A9A5A, OCHRE = 0xC89A3A, RUST = 0xB03A2A;

    private BodyClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(LAYER, BodyClient::render));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && BodyClientState.get().noSprint() && mc.player.isSprinting()) {
                mc.player.setSprinting(false);
            }
        });
    }

    /** Food poisoning green, lung sickness grey, infection red, Resonance sickness blue. */
    static final int[] SICK_COLOURS = {0x7AA040, 0x9A9A90, 0xB04030, 0x4A80D0};

    /** x, y, width, height of each part in the 16 x 27 figure, in {@link BodyPart} order (seen from behind). */
    private static final int[][] BOXES = {
            {5, 0, 6, 6},    // head
            {5, 7, 6, 9},    // torso
            {1, 7, 3, 9},    // left arm
            {12, 7, 3, 9},   // right arm
            {5, 17, 3, 10},  // left leg
            {8, 17, 3, 10},  // right leg
    };

    /** The armour slot that covers each part, in {@link BodyPart} order (boots count for the legs too). */
    private static final EquipmentSlot[] COVER = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.CHEST,
            EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.LEGS};

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;
        BodySync s = BodyClientState.get();
        if (s.blur() > 0.01f) vignette(g, s.blur());
    }

    /** The 16 x 27 body figure with its top left at x, y. */
    public static void figure(GuiGraphics g, int x, int y, Player player) {
        BodySync s = BodyClientState.get();
        float overall = player.getMaxHealth() > 0 ? player.getHealth() / player.getMaxHealth() : 1f;
        for (BodyPart p : BodyPart.values()) {
            int i = p.ordinal();
            float f = s.present() ? s.fractions()[i] : overall;
            boolean armoured = !player.getItemBySlot(COVER[i]).isEmpty()
                    || (COVER[i] == EquipmentSlot.LEGS && !player.getItemBySlot(EquipmentSlot.FEET).isEmpty());
            part(g, x, y, BOXES[i], f, armoured, (s.bandaged() & 1 << i) != 0, (s.splinted() & 1 << i) != 0);
        }
    }

    /**
     * One small coloured drop per active sickness, stacked down from x, y and pulsing slowly (no names on the HUD;
     * the Ledger's Body page names them and their cures).
     */
    public static void sickness(GuiGraphics g, int x, int y, long now) {
        int sick = BodyClientState.get().sick();
        if (sick == 0) return;
        int a = Math.round((0.7f + 0.3f * (float) Math.sin(now / 500.0)) * 255) << 24;
        for (Sickness k : Sickness.values()) {
            if ((sick & 1 << k.ordinal()) == 0) continue;
            int c = a | SICK_COLOURS[k.ordinal() % SICK_COLOURS.length];
            g.fill(x + 1, y, x + 4, y + 1, c);
            g.fill(x, y + 1, x + 5, y + 5, c);
            g.fill(x + 1, y + 5, x + 4, y + 6, c);
            g.fill(x + 1, y + 2, x + 2, y + 3, a | 0xFFFFFF);   // the glint
            y += 7;
        }
    }

    private static void part(GuiGraphics g, int ox, int oy, int[] b, float f, boolean armoured, boolean bandaged, boolean splinted) {
        int x = ox + b[0], y = oy + b[1], w = b[2], h = b[3];
        boolean broken = f <= 0.001f;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, broken ? BROKEN_EDGE : armoured ? STEEL : OUTLINE);
        g.fill(x, y, x + w, y + h, broken ? BROKEN : tint(f));
        if (bandaged) g.fill(x, y + h / 2 - 1, x + w, y + h / 2 + 1, 0xFFF0F0E8);
        if (splinted) g.fill(x + w / 2, y, x + w / 2 + 1, y + h, 0xFF8B5A2B);
    }

    /** The kit's health tint: sage at full, ochre at half, rust at zero (opaque ARGB). The Ledger's Body page uses it too. */
    public static int tint(float f) {
        f = Math.max(0, Math.min(1, f));
        return f > 0.5f ? Bezel.mix(OCHRE, SAGE, (f - 0.5f) * 2) : Bezel.mix(RUST, OCHRE, f * 2);
    }

    private static void vignette(GuiGraphics g, float blur) {
        int w = g.guiWidth(), h = g.guiHeight();
        int a = (int) (Math.min(1f, blur) * 200) << 24;
        int band = Math.max(8, (int) (Math.min(w, h) * 0.25f * blur));
        g.fillGradient(0, 0, w, band, a, 0);
        g.fillGradient(0, h - band, w, h, 0, a);
    }
}
