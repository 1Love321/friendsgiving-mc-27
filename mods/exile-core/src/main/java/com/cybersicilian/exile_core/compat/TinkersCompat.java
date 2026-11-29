package com.cybersicilian.exile_core.compat;

import net.neoforged.bus.api.IEventBus;

/**
 * Neo Tinkers' (mod id {@code tconstruct}), the pack's one gear system. Wired by data alone: its weapons sit in the
 * {@code exile_core:weapons/*} item tags (sword, dagger, cleaver, swasher, kama and axes are Blades; sledge hammer,
 * war pick and battlesign are Blunt; javelin and scythe are Polearms), a thrown javelin is a polearm projectile
 * ({@code exile_core:projectiles/polearms}), and bows, crossbows, shurikens and throwing axes train Archery as
 * projectiles. Its stations are workshop furniture. Tinkers' screens take no vanilla XP, so Core's XP removal leaves
 * them working. Smithing XP for the forge and smeltery is Exile Tinkers' job, through {@code ExileXp.award}.
 */
final class TinkersCompat {
    private TinkersCompat() {}

    static void init(IEventBus game) {
        // Data only; kept so every roster mod has one guarded entry point.
    }
}
