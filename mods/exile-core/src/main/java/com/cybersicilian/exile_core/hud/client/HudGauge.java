package com.cybersicilian.exile_core.hud.client;

import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * One row on the HUD plate: a small icon and a bar, with no words or numbers (one-mod rule: feedback is diegetic).
 * Any mod adds one with {@link HudPlate#gauge}, so stamina (the parkour fork), mana (an Iron's Spells compat class)
 * or a vehicle's fuel join the same corner instead of drawing their own bar somewhere else.
 *
 * <p>{@link #read} runs every frame. Return null to leave the row out, so a gauge shows only while it means
 * something (air while under water, adrenaline while it builds).
 */
@FunctionalInterface
public interface HudGauge {
    @Nullable Reading read(LocalPlayer player, long nowMs);

    /** How the row asks for attention, if at all. */
    enum Signal {
        NONE,
        /** Full and ready to spend: a glint runs along the bar. */
        READY,
        /** Running out: the bar's track pulses red. */
        LOW,
        /** You just tried and it wasn't there: the bar shudders and its track pulses red. */
        SHUDDER
    }

    /**
     * What a gauge shows this frame. {@code colour} is the bar's ARGB fill. {@code icon} is drawn at half size
     * beside the bar; {@link ItemStack#EMPTY} draws a small pip in the bar's colour instead.
     */
    record Reading(float fraction, int colour, ItemStack icon, Signal signal) {
        public Reading {
            fraction = Mth.clamp(fraction, 0f, 1f);
        }

        public static Reading of(float fraction, int colour, ItemStack icon) {
            return new Reading(fraction, colour, icon, Signal.NONE);
        }

        public Reading with(Signal s) {
            return new Reading(fraction, colour, icon, s);
        }
    }
}
