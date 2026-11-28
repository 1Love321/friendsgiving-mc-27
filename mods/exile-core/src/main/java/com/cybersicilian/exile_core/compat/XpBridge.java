package com.cybersicilian.exile_core.compat;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;

/**
 * The opening in vanilla XP removal for the Resonance bridge (design bible: What the pack removes, XP costs become
 * Resonance). Exile Core cancels every vanilla XP and level change, so a screen that charges levels (Apotheosis
 * reforging and augmenting, Apothic Enchanting, the anvil) can never be paid. Exile Tinkers owns the bridge: while it
 * has a player {@link #begin begun}, Core lets that player's XP and level changes through, so the bridge can lend
 * levels worth the player's Resonance when the screen opens, let the screen charge them, and on {@link #end} take the
 * levels spent out of Resonance and zero the bar again. Orbs stay removed throughout.
 */
public final class XpBridge {
    private static final Set<UUID> OPEN = ConcurrentHashMap.newKeySet();

    private XpBridge() {}

    public static void begin(Player player) { OPEN.add(player.getUUID()); }

    public static void end(Player player) { OPEN.remove(player.getUUID()); }

    /** True while the bridge is settling this player's XP; Core's removal then stands aside. */
    public static boolean isOpen(Player player) { return OPEN.contains(player.getUUID()); }
}
