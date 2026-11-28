package com.cybersicilian.exile_frontier.world;

import com.cybersicilian.exile_frontier.ExileFrontier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/** Frontier biome keys. The biomes themselves are data: data/exile_frontier/worldgen/biome. */
public final class FrontierBiomes {
    public static final ResourceKey<Biome> VERDIGRIS_WILDS =
            ResourceKey.create(Registries.BIOME, ExileFrontier.id("verdigris_wilds"));

    private FrontierBiomes() {
    }
}
