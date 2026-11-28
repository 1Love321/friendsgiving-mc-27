package com.cybersicilian.exile_wilderness.world;

import com.cybersicilian.exile_wilderness.ExileWilderness;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public final class WildBiomes {
    public static final ResourceKey<Biome> REDWOOD_GROVE = ResourceKey.create(Registries.BIOME, ExileWilderness.id("redwood_grove"));

    private WildBiomes() {
    }
}
