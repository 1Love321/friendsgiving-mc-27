package com.cybersicilian.exile_core.hud.client;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.body.client.BodyClient;
import com.cybersicilian.exile_core.ledger.client.LedgerHud;
import com.cybersicilian.exile_core.ledger.client.LedgerScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The HUD (design bible, The UI kit: "one layout for calories, limbs, stamina, the skill you're training and Curios,
 * in the same corner every time. Vanilla's hearts, hunger and XP bars are hidden"). One instrument in the bottom
 * right corner, the corner chat, the boss bar, effects and toasts leave free:
 *
 * <pre>
 *   ┌───────────────────────────┐
 *   │ ┌──┐ •  ✶ ┄┄┄┄┄┄┄┄┄       │  secondary readings, thin, only while they matter
 *   │ │fig│   ✶ ┄┄┄┄┄┄┄┄┄       │
 *   │ │   │   ◍ ||||/ |||        │  the primary reading: calories, big
 *   │ └──┘                      │
 *   │━━━━━━━━━━━━━━━━━━━━━━━━━━━│  a brass rule
 *   │ ▣ ──┴──▼────┴──────       │  the skill you're training, small
 *   └───────────────────────────┘
 * </pre>
 *
 * <b>Hierarchy:</b> the limbs (which replace the hearts) and calories are the big pieces; secondary readings
 * (adrenaline, air, and other mods' through {@link #gauge}) are thin rows that appear above calories only while they
 * matter; the skill is a small scale under the rule. <b>Cohesion:</b> the brass bezel ({@link Bezel}), the layout
 * and the slot each reading sits in never change. <b>Diegesis:</b> what fills the bezel is the instrument you carry
 * ({@link HudFace}): chalk on slate by default, dial glass while you carry an item tagged
 * {@code exile_core:hud_face/gauge}, an amber screen for {@code exile_core:hud_face/lamp}. Readings ease toward
 * their values, so needles swing and tallies fill. No words or numbers: exact values are the Ledger's.
 *
 * <p>Nothing shows in creative or spectator. If the window is too narrow for the plate beside the hotbar, it sits
 * above the hotbar's right end. A dev can force a face with {@code -Dexile.hud.face=slate|gauge|lamp}.
 */
public final class HudPlate {
    static final ResourceLocation LAYER = id("plate");
    /** First Aid New's own body overlay: the plate's figure reads the same damage model, so it would be a second one. */
    static final ResourceLocation FIRST_AID_FIGURE = ResourceLocation.fromNamespaceAndPath("firstaid", "hud_overlay");
    /** What the plate replaces. The mount's hearts, the jump meter and the hotbar stay vanilla. */
    static final Set<ResourceLocation> HIDDEN = Set.of(VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.AIR_LEVEL, VanillaGuiLayers.EXPERIENCE_BAR,
            VanillaGuiLayers.EXPERIENCE_LEVEL, FIRST_AID_FIGURE);
    public static final TagKey<Item> GAUGE_FACE = ItemTags.create(id("hud_face/gauge"));
    public static final TagKey<Item> LAMP_FACE = ItemTags.create(id("hud_face/lamp"));

    /** Secondary row order, bottom (nearest calories) first. Gaps leave room for other mods' gauges. */
    public static final int ORDER_STAMINA = 10, ORDER_MANA = 20, ORDER_ADRENALINE = 30, ORDER_AIR = 40;

    static final int MARGIN = 3, FIG_W = 16, FIG_H = 27, DROP_W = 5, ICON = 8;
    static final int COL_X = FIG_W + 2 + DROP_W + 2;
    static final int INNER_W = COL_X + HudFace.PRIMARY_W;
    static final int W = INNER_W + Bezel.INSET * 2;
    static final int AIR_COLOUR = 0xFF6FA8D8;
    /** How fast a shown value catches up with its reading, per second. */
    static final float EASE = 8f;

    record Entry(ResourceLocation id, int order, HudGauge gauge) {}

    record Row(ResourceLocation id, HudGauge.Reading reading) {}

    static final List<Entry> GAUGES = new ArrayList<>();
    @Nullable static Entry primary;
    static final Map<ResourceLocation, Float> SHOWN = new HashMap<>();
    static final ResourceLocation TAPE = id("tape");
    static long lastFrame;
    static int faceTick = -1;
    static HudFace face = HudFace.SLATE;

    private HudPlate() {}

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, path);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(LAYER, HudPlate::render));
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre e) -> {
            if (HIDDEN.contains(e.getName())) e.setCanceled(true);
        });
        gauge(id("air"), ORDER_AIR, HudPlate::air);
    }

    /** Sets the plate's one primary reading, its biggest after the limbs (Exile Core's calories). */
    public static synchronized void primary(ResourceLocation id, HudGauge gauge) {
        primary = new Entry(id, 0, gauge);
    }

    /**
     * Adds (or replaces, by id) a secondary reading. Rows stack upward from the primary in {@code order}; see the
     * {@code ORDER_} constants. Client side only; call it during client setup.
     */
    public static synchronized void gauge(ResourceLocation id, int order, HudGauge gauge) {
        GAUGES.removeIf(e -> e.id.equals(id));
        GAUGES.add(new Entry(id, order, gauge));
        GAUGES.sort(Comparator.comparingInt(Entry::order));
    }

    /** Air, while it's short: under water, or still refilling after. */
    static HudGauge.Reading air(LocalPlayer p, long now) {
        int max = p.getMaxAirSupply(), air = p.getAirSupply();
        if (air >= max && !p.isEyeInFluid(FluidTags.WATER)) return null;
        float f = Math.max(0, air) / (float) max;
        return new HudGauge.Reading(f, AIR_COLOUR, HudGlyph.BUBBLE, f < 0.2f ? HudGauge.Signal.LOW : HudGauge.Signal.NONE);
    }

    static synchronized List<Row> rows(LocalPlayer p, long now) {
        List<Row> rows = new ArrayList<>(GAUGES.size());
        for (Entry e : GAUGES) {
            HudGauge.Reading r = e.gauge.read(p, now);
            if (r != null) rows.add(new Row(e.id, r));
        }
        return rows;
    }

    @Nullable
    static synchronized Row primaryRow(LocalPlayer p, long now) {
        if (primary == null) return null;
        HudGauge.Reading r = primary.gauge.read(p, now);
        return r == null ? null : new Row(primary.id, r);
    }

    /** The instrument you carry decides the face; checked once a tick. */
    static HudFace face(LocalPlayer p) {
        String forced = System.getProperty("exile.hud.face");
        if (forced != null) {
            return switch (forced.toLowerCase(Locale.ROOT)) {
                case "gauge" -> HudFace.GAUGE;
                case "lamp" -> HudFace.LAMP;
                default -> HudFace.SLATE;
            };
        }
        if (p.tickCount != faceTick) {
            faceTick = p.tickCount;
            face = carries(p, LAMP_FACE) ? HudFace.LAMP : carries(p, GAUGE_FACE) ? HudFace.GAUGE : HudFace.SLATE;
        }
        return face;
    }

    /** Anywhere on you: the hotbar, the pack, worn armour or the off hand. */
    static boolean carries(LocalPlayer p, TagKey<Item> tag) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(tag)) return true;
        return false;
    }

    /** Moves the shown value for {@code id} toward {@code target}, frame-rate independent. */
    static float ease(ResourceLocation id, float target, float dt) {
        float shown = SHOWN.getOrDefault(id, target);
        shown += (target - shown) * Math.min(1f, dt * EASE);
        SHOWN.put(id, shown);
        return shown;
    }

    static int shake(HudGauge.Reading r, long now) {
        return r.signal() == HudGauge.Signal.SHUDDER ? Math.round(Mth.sin(now / 25f) * 1.5f) : 0;
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || mc.screen instanceof LedgerScreen) return;
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;   // creative and spectator
        long now = System.currentTimeMillis();
        float dt = lastFrame == 0 ? 1f : Math.min(1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        HudFace f = face(p);
        Row main = primaryRow(p, now);
        List<Row> rows = rows(p, now);
        int bodyH = Math.max(FIG_H, HudFace.PRIMARY_H + (rows.isEmpty() ? 0 : rows.size() * HudFace.SECONDARY_H + 1));
        int innerH = bodyH + 3 + HudFace.TAPE_H;
        int h = innerH + Bezel.INSET * 2;
        int x = g.guiWidth() - MARGIN - W;
        int bottom = g.guiHeight() - MARGIN;
        if (x < g.guiWidth() / 2 + 91 + 4) bottom -= 23;   // too narrow: above the hotbar's right end
        int y = bottom - h;
        int ix = x + Bezel.INSET, iy = y + Bezel.INSET;

        f.plate(g, ix, iy, INNER_W, innerH, now);
        f.figure(g, ix, iy + bodyH - FIG_H, BodyClient.readout(p), now);
        BodyClient.sickness(g, ix + FIG_W + 2, iy, now);
        int cx = ix + COL_X;
        if (main != null) {
            f.primary(g, cx + shake(main.reading, now), iy + bodyH - HudFace.PRIMARY_H, main.reading,
                    ease(main.id, main.reading.fraction(), dt), now);
        }
        int ry = iy + bodyH - HudFace.PRIMARY_H - HudFace.SECONDARY_H;
        for (Row r : rows) {
            f.secondary(g, cx + shake(r.reading, now), ry, r.reading, ease(r.id, r.reading.fraction(), dt), now);
            ry -= HudFace.SECONDARY_H;
        }

        int ty = iy + bodyH + 1;
        Bezel.rule(g, ix - 1, ty, INNER_W + 2);
        tape(g, f, ix, ty + 2, dt, now);
        f.overlay(g, ix, iy, INNER_W, innerH, now);
        Bezel.frame(g, x, y, W, h);
        LedgerHud.renderAbove(g, x, y, W, now);
    }

    /** The skill you're training: its icon, then the face's scale with the pointer at its progress. */
    static void tape(GuiGraphics g, HudFace f, int x, int y, float dt, long now) {
        int sx = x + ICON + 3, sw = INNER_W - ICON - 5;
        LedgerHud.Training t = LedgerHud.training(now);
        if (t == null) {
            f.tape(g, sx, y, sw, 0f, false, 110, now);
            return;
        }
        int hop = LedgerHud.hop(t, now);
        LedgerHud.skillIcon(g, t.skill(), x, y - hop, ICON);
        if (t.alpha() < 255) {   // items ignore alpha, so dim the icon under a veil of the face's ground
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x, y - hop, x + ICON, y - hop + ICON, Bezel.fade(f.ground(), 255 - t.alpha()));
            g.pose().popPose();
        }
        f.tape(g, sx, y, sw, ease(TAPE, t.fraction(), dt), t.levelled(), t.alpha(), now);
    }
}
