package com.cybersicilian.exile_wilderness.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** A redwood size class: trunk width (1, 3, 5 or 7), a height range, and the chance it grows hollow. */
public record RedwoodConfig(int width, int minHeight, int maxHeight, float hollowChance) implements FeatureConfiguration {
    public static final Codec<RedwoodConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 7).fieldOf("width").forGetter(RedwoodConfig::width),
            Codec.intRange(12, 300).fieldOf("min_height").forGetter(RedwoodConfig::minHeight),
            Codec.intRange(12, 300).fieldOf("max_height").forGetter(RedwoodConfig::maxHeight),
            Codec.floatRange(0, 1).optionalFieldOf("hollow_chance", 0f).forGetter(RedwoodConfig::hollowChance)
    ).apply(i, RedwoodConfig::new));
}
