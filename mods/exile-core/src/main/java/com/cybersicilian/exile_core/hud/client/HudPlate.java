package com.cybersicilian.exile_core.hud.client;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.body.client.BodyClient;
import com.cybersicilian.exile_core.ledger.client.LedgerHud;
import com.cybersicilian.exile_core.ledger.client.LedgerScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The HUD (design bible, The UI kit: "one layout for calories, limbs, stamina, the skill you're training and Curios,
 * in the same corner every time. Vanilla's hearts, hunger and XP bars are hidden"). One brass plate in the bottom
 * right corner, the corner chat, the boss bar, effects and toasts leave free:
 *
 * <pre>
 *   ┌──────────────────────────────┐
 *   │ [skill] ═══════════════════  │  the skill you're training (Ledger)
 *   │ ┌──┐ •  [icon] ════════      │  gauges, stacked upward: adrenaline, air, ...
 *   │ │fig│ • [icon] ════════      │
 *   │ └──┘    [bread] ════════     │  calories, always the bottom row
 *   └──────────────────────────────┘
 * </pre>
 *
 * The limb figure (Body) always shows now that the hearts are gone; it is calm when you're well. Sickness drops sit
 * beside it. Gauges come from {@link #gauge}, so other mods' meters join this plate rather than drawing their own.
 * Above the plate: other skills trained in the last few seconds, the Ledger's bookmark while a pick waits and a
 * quill when a note is written ({@link LedgerHud#renderAbove}). No words or numbers anywhere: exact values are the
 * Ledger's. In creative only the skill rows show, without the plate.
 *
 * <p>If the window is too narrow for the plate beside the hotbar, it sits above the hotbar's right end instead.
 */
public final class HudPlate {
    static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "plate");
    /** First Aid New's own body overlay: the plate's figure reads the same damage model, so it would be a second one. */
    static final ResourceLocation FIRST_AID_FIGURE = ResourceLocation.fromNamespaceAndPath("firstaid", "hud_overlay");
    /** What the plate replaces. The mount's hearts, the jump meter and the hotbar stay vanilla. */
    static final Set<ResourceLocation> HIDDEN = Set.of(VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.AIR_LEVEL, VanillaGuiLayers.EXPERIENCE_BAR,
            VanillaGuiLayers.EXPERIENCE_LEVEL, FIRST_AID_FIGURE);

    /** Row order, bottom first. Gaps leave room for other mods' gauges. */
    public static final int ORDER_CALORIES = 0, ORDER_STAMINA = 10, ORDER_MANA = 20, ORDER_ADRENALINE = 30, ORDER_AIR = 40;

    static final int MARGIN = 3, FIG_W = 16, FIG_H = 27, DROP_W = 5, ICON = 8, BAR_W = 36, BAR_H = 4, ROW = 9;
    public static final int SKILL_ROW = 10;
    static final int GAUGE_X = FIG_W + 2 + DROP_W + 2;
    public static final int INNER_W = GAUGE_X + ICON + 2 + BAR_W;
    public static final int W = INNER_W + Bezel.INSET * 2;
    static final int AIR_COLOUR = 0xFF9CC8F0, LOW_TRACK = 0xFF6A1C14;

    record Entry(ResourceLocation id, int order, HudGauge gauge) {}

    static final List<Entry> GAUGES = new ArrayList<>();

    private HudPlate() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(LAYER, HudPlate::render));
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre e) -> {
            if (HIDDEN.contains(e.getName())) e.setCanceled(true);
        });
        gauge(ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "air"), ORDER_AIR, HudPlate::air);
    }

    /**
     * Adds (or replaces, by id) a row on the plate. Rows stack upward in {@code order}; see the {@code ORDER_}
     * constants. Client side only; call it during client setup.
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
        return new HudGauge.Reading(f, AIR_COLOUR, ItemStack.EMPTY, f < 0.2f ? HudGauge.Signal.LOW : HudGauge.Signal.NONE);
    }

    static synchronized List<HudGauge.Reading> read(LocalPlayer p, long now) {
        List<HudGauge.Reading> rows = new ArrayList<>(GAUGES.size());
        for (Entry e : GAUGES) {
            HudGauge.Reading r = e.gauge.read(p, now);
            if (r != null) rows.add(r);
        }
        return rows;
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator() || mc.screen instanceof LedgerScreen) return;
        long now = System.currentTimeMillis();
        boolean survival = mc.gameMode != null && mc.gameMode.canHurtPlayer();
        List<HudGauge.Reading> rows = survival ? read(p, now) : List.of();
        int bodyH = survival ? Math.max(FIG_H, rows.size() * ROW - 1) : 0;
        int h = SKILL_ROW + (survival ? 2 + bodyH : 0) + Bezel.INSET * 2;
        int x = g.guiWidth() - MARGIN - W;
        int bottom = g.guiHeight() - MARGIN;
        if (x < g.guiWidth() / 2 + 91 + 4) bottom -= 23;   // too narrow: above the hotbar's right end
        int y = bottom - h;
        if (survival) Bezel.plate(g, x, y, W, h);
        int cx = x + Bezel.INSET, cy = y + Bezel.INSET;
        LedgerHud.renderTraining(g, cx, cy, INNER_W, survival, now);
        if (survival) {
            int by = cy + SKILL_ROW + 2;
            BodyClient.figure(g, cx, by + bodyH - FIG_H, p);
            BodyClient.sickness(g, cx + FIG_W + 2, by, now);
            int ry = by + bodyH - ROW + 1;
            for (HudGauge.Reading r : rows) {
                row(g, cx + GAUGE_X, ry, r, now);
                ry -= ROW;
            }
        }
        LedgerHud.renderAbove(g, x, y, W, now);
    }

    /** One gauge: its icon (or a pip), then the bar. */
    static void row(GuiGraphics g, int x, int y, HudGauge.Reading r, long now) {
        HudGauge.Signal s = r.signal();
        int shake = s == HudGauge.Signal.SHUDDER ? Math.round(Mth.sin(now / 25f) * 1.5f) : 0;
        if (r.icon().isEmpty()) {
            g.fill(x + 2, y + 2, x + 6, y + 6, Bezel.OUTLINE);
            g.fill(x + 3, y + 3, x + 5, y + 5, r.colour());
        } else {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(0.5f, 0.5f, 1f);
            g.renderItem(r.icon(), 0, 0);
            g.pose().popPose();
        }
        int track = Bezel.TRACK;
        if (s == HudGauge.Signal.LOW || s == HudGauge.Signal.SHUDDER) {
            track = Bezel.mix(Bezel.TRACK, LOW_TRACK, 0.5f + 0.5f * Mth.sin(now / 300f));
        }
        int bx = x + ICON + 2 + shake, by = y + (ICON - BAR_H) / 2;
        Bezel.bar(g, bx, by, BAR_W, BAR_H, r.fraction(), r.colour(), track, 255);
        if (s == HudGauge.Signal.READY) glint(g, bx, by, BAR_W, BAR_H, now);
    }

    /** A soft highlight running along a full bar. */
    static void glint(GuiGraphics g, int x, int y, int w, int h, long now) {
        int at = (int) ((now / 6) % (w + 24)) - 12;
        for (int i = 0; i < 6; i++) {
            int gx = x + at + i;
            if (gx >= x && gx < x + w) g.fill(gx, y, gx + 1, y + h, Bezel.fade(0xFFFFFFFF, 150 - Math.abs(i - 3) * 40));
        }
    }
}
