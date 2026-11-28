package com.cybersicilian.exile_wilderness.world;

import com.cybersicilian.exile_wilderness.ExileWilderness;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/**
 * Only loaded when TerraBlender is installed. One overworld region where the redwood grove takes the place of old
 * growth spruce taiga: cool, wet, inland, the climate redwoods want.
 */
public final class TerraBlenderCompat {
    private TerraBlenderCompat() {
    }

    public static void registerRegions() {
        Regions.register(new GroveRegion());
    }

    static final class GroveRegion extends Region {
        GroveRegion() {
            super(ExileWilderness.id("overworld"), RegionType.OVERWORLD, 2);
        }

        @Override
        public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
            addModifiedVanillaOverworldBiomes(mapper, builder -> {
                builder.replaceBiome(Biomes.OLD_GROWTH_SPRUCE_TAIGA, WildBiomes.REDWOOD_GROVE);
                builder.replaceBiome(Biomes.OLD_GROWTH_PINE_TAIGA, WildBiomes.REDWOOD_GROVE);
            });
        }
    }
}
