package com.cybersicilian.exile_core.ledger.client;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile_core.hud.client.Bezel;
import com.cybersicilian.exile_core.ledger.Ledger;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Ledger's part of the HUD plate ({@code hud/client/HudPlate}), with no words or numbers (one-mod rule:
 * feedback is diegetic). Exact XP, levels and multipliers are the Ledger's.
 * <ul>
 *   <li><b>The skill you're training</b>, the plate's top row: the last skill that gained XP, as its icon and a bar
 *       filling toward the next level (gold, with a little hop, on a level-up). It stays, dimmed, once you stop.</li>
 *   <li><b>Other skills</b> trained in the last few seconds stack above the plate the same way and fade.</li>
 *   <li><b>A red bookmark</b> stands out of the plate's top edge while a perk, pick or feat waits, fluttering for a
 *       few seconds when one becomes free.</li>
 *   <li><b>A quill</b> beside it for a moment when a note is written.</li>
 * </ul>
 */
public final class LedgerHud {
    static final long SHOW_MS = 3500, LEVEL_MS = 6000, REMIND_MS = 8000, NOTE_MS = 4000, FADE_MS = 600;
    static final int MAX_LINES = 3, LINE_H = 11, ICON = 10, IDLE_ALPHA = 150;
    static final int GAIN = 0xFF6FA8D8, LEVEL = 0xFFFFD27A, RIBBON = 0xFF8A2A22, PAPER = 0xFFEADCB8, INK = 0xFF8C785A;

    /** One skill's recent gains, merged. */
    static final class Line {
        final Skill skill;
        long amount;
        int level;
        float fraction, multiplier;
        boolean leveled;
        long until;

        Line(Skill skill) { this.skill = skill; }
    }

    static final Deque<Line> LINES = new ArrayDeque<>();
    /** The skill you're training: the last line gained, kept after it expires. Null until the first gain. */
    static Line training;
    static Ledger.Hud hud = Ledger.Hud.EMPTY;
    static long remindUntil, noteUntil;
    /** A note was written and the Notes page has not been opened since: the inventory ribbon shows a quill dot. */
    static boolean notesUnread;

    /** Stand-in icons per skill until the Ledger's skill sprites land (#218): {@code ledger/skill/<id>} wins when present. */
    static final Map<Skill, Item> ICONS = new EnumMap<>(Skill.class);

    static {
        ICONS.put(Skill.MINING, Items.IRON_PICKAXE);
        ICONS.put(Skill.LOGGING, Items.IRON_AXE);
        ICONS.put(Skill.FARMING, Items.WHEAT);
        ICONS.put(Skill.FISHING, Items.FISHING_ROD);
        ICONS.put(Skill.EXPLORATION, Items.COMPASS);
        ICONS.put(Skill.TRADE, Items.EMERALD);
        ICONS.put(Skill.AGILITY, Items.FEATHER);
        ICONS.put(Skill.SMITHING, Items.ANVIL);
        ICONS.put(Skill.ENGINEERING, Items.PISTON);
        ICONS.put(Skill.ARCANA, Items.AMETHYST_SHARD);
        ICONS.put(Skill.ALCHEMY, Items.GLASS_BOTTLE);
        ICONS.put(Skill.COOKING, Items.BREAD);
        ICONS.put(Skill.CONSTRUCTION, Items.BRICKS);
        ICONS.put(Skill.TAILORING, Items.STRING);
        ICONS.put(Skill.BLADES, Items.IRON_SWORD);
        ICONS.put(Skill.BLUNT, Items.MACE);
        ICONS.put(Skill.POLEARMS, Items.TRIDENT);
        ICONS.put(Skill.ARCHERY, Items.BOW);
        ICONS.put(Skill.CHANNELING, Items.BLAZE_ROD);
        ICONS.put(Skill.SUMMONING, Items.BONE);
        ICONS.put(Skill.DEFENSE, Items.SHIELD);
    }

    private LedgerHud() {}

    // ---- State, fed by LedgerClient's packet hooks -------------------------------------------------------------

    static void gain(Ledger.Gain g) {
        long now = System.currentTimeMillis();
        Line line = LINES.stream().filter(l -> l.skill == g.skillEnum() && l.until > now).findFirst().orElse(null);
        if (line == null) {
            line = new Line(g.skillEnum());
            LINES.addFirst(line);
            while (LINES.size() > MAX_LINES) LINES.removeLast();
        } else {
            LINES.remove(line);
            LINES.addFirst(line);
        }
        line.amount += g.amount();
        line.level = g.level();
        line.fraction = g.fraction();
        line.multiplier = g.multiplier();
        line.leveled |= g.leveled();
        line.until = now + (line.leveled ? LEVEL_MS : SHOW_MS);
        training = line;
    }

    static void hud(Ledger.Hud h) {
        boolean more = h.perkFree() > hud.perkFree() || h.picksFree() > hud.picksFree() || h.featsFree() > hud.featsFree();
        if (more && h.waiting()) remindUntil = System.currentTimeMillis() + REMIND_MS;
        hud = h;
    }

    static void noted() {
        noteUntil = System.currentTimeMillis() + NOTE_MS;
        notesUnread = true;
    }

    /** Called when the Ledger shows its Notes page. */
    static void notesRead() { notesUnread = false; }

    // ---- Drawing, called by the plate --------------------------------------------------------------------------

    /**
     * The plate's top row, {@code w} wide at x, y: the skill you're training. On the plate an empty track holds the
     * place until the first gain and the row dims once idle; without the plate (creative) it fades out instead.
     */
    public static void renderTraining(GuiGraphics g, int x, int y, int w, boolean plate, long now) {
        LINES.removeIf(l -> l.until <= now);
        int barX = x + ICON + 2, barW = w - ICON - 2;
        Line l = training;
        if (l == null) {
            if (plate) Bezel.bar(g, barX, y + 4, barW, 3, 0f, GAIN, Bezel.TRACK, IDLE_ALPHA);
            return;
        }
        int alpha = Math.round(255 * Mth.clamp((l.until - now) / (float) FADE_MS, 0f, 1f));
        if (plate) alpha = Math.max(IDLE_ALPHA, alpha);
        if (alpha <= 8) return;
        line(g, l, x, y, barW, alpha, now);
    }

    /** What stands above the plate whose top left is x, top and which is {@code w} wide. */
    public static void renderAbove(GuiGraphics g, int x, int top, int w, long now) {
        int y = top - 3 - LINE_H;
        for (Line l : LINES) {
            if (l == training) continue;
            int alpha = Math.round(255 * Mth.clamp((l.until - now) / (float) FADE_MS, 0f, 1f));
            if (alpha > 8) line(g, l, x + Bezel.INSET, y, 36, alpha, now);
            y -= LINE_H;
        }
        if (hud.waiting()) bookmark(g, x + w - 12, top, now < remindUntil ? now : -1);
        if (now < noteUntil) quill(g, x + w - 27, top, Math.round(255 * Mth.clamp((noteUntil - now) / (float) FADE_MS, 0f, 1f)));
    }

    /** A skill's icon and its bar, {@code barW} wide, at {@code alpha}. */
    static void line(GuiGraphics g, Line l, int x, int y, int barW, int alpha, long now) {
        boolean live = l.until > now;
        int hop = live && l.leveled ? Math.round(Math.abs(Mth.sin((now % 700) / 700f * Mth.PI)) * 2) : 0;
        skillIcon(g, l.skill, x, y - hop);
        if (alpha < 255) {   // items ignore alpha, so dim the icon under a veil of the plate's own fill
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x, y - hop, x + ICON, y - hop + ICON, Bezel.fade(0xFF261C12, 255 - alpha));
            g.pose().popPose();
        }
        Bezel.bar(g, x + ICON + 2, y + 4, barW, 3, l.fraction, live && l.leveled ? LEVEL : GAIN, Bezel.TRACK, alpha);
    }

    /** A skill's 10 x 10 icon: its Ledger sprite when the resource pack has one, else a stand-in item. */
    static void skillIcon(GuiGraphics g, Skill skill, int x, int y) {
        ResourceLocation sprite = LedgerScreen.sprite("skill/" + skill.id());
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(ICON / 16f, ICON / 16f, 1f);
        if (Bezel.hasSprite(sprite)) g.blitSprite(sprite, 0, 0, 16, 16);
        else g.renderItem(new ItemStack(ICONS.getOrDefault(skill, Items.BOOK)), 0, 0);
        g.pose().popPose();
    }

    /** The Ledger's red bookmark standing out of the plate's top edge; it sways while {@code flutterAt} >= 0. */
    static void bookmark(GuiGraphics g, int x, int top, long flutterAt) {
        int bx = x + (flutterAt >= 0 ? Math.round(Mth.sin((flutterAt % 1600) / 1600f * Mth.TWO_PI)) : 0);
        g.fill(bx, top - 7, bx + 6, top + 2, RIBBON);
        g.fill(bx, top - 9, bx + 2, top - 7, RIBBON);       // the notched end
        g.fill(bx + 4, top - 9, bx + 6, top - 7, RIBBON);
        g.fill(bx + 2, top - 5, bx + 4, top - 3, LEVEL);    // a brass eyelet
    }

    /** A slip of paper with a quill, standing out of the plate's top edge. */
    static void quill(GuiGraphics g, int x, int top, int alpha) {
        if (alpha <= 8) return;
        int qy = top - 9;
        g.fill(x, qy + 2, x + 8, top + 1, Bezel.fade(PAPER, alpha));
        g.fill(x + 1, qy + 5, x + 7, qy + 6, Bezel.fade(INK, alpha));
        g.fill(x + 1, qy + 7, x + 5, qy + 8, Bezel.fade(INK, alpha));
        for (int i = 0; i < 5; i++) g.fill(x + 6 + i, qy + 4 - i, x + 7 + i, qy + 5 - i, Bezel.fade(0xFFF4E8C8, alpha));
    }
}
