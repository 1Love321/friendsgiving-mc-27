package com.cybersicilian.exile_core.compat;

import com.cybersicilian.exile_core.ExileCore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Apotheosis (mod id {@code apotheosis}; Apothic Enchanting is {@code apothic_enchanting}). It has no skill of its own:
 * its XP costs become Resonance (design bible: What the pack removes). Reforging and augmenting check
 * {@code player.experienceLevel} and charge with {@code giveExperiencePoints}; with Core's XP removal a player always
 * has level 0, so those screens open and work but refuse to pay out. They do not crash. The fix is Exile Tinkers'
 * Resonance bridge through {@link XpBridge}, or level costs set to 0 in Apotheosis' config with Resonance charged
 * instead. Until the bridge ships, this warns once at startup.
 */
final class ApotheosisCompat {
    private ApotheosisCompat() {}

    static void init(IEventBus game) {
        if (!ModList.get().isLoaded("exile_tinkers")) {
            ExileCore.LOGGER.warn("Apotheosis is loaded without Exile Tinkers: its level costs have no Resonance bridge,"
                    + " so reforging and augmenting cannot be paid");
        }
    }
}
