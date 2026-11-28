package com.cybersicilian.exile_wilderness.world;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Places one redwood at the feature origin (the surface, from the placed feature's heightmap). */
public final class RedwoodFeature extends Feature<RedwoodConfig> {
    public RedwoodFeature() {
        super(RedwoodConfig.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<RedwoodConfig> ctx) {
        RedwoodConfig c = ctx.config();
        RandomSource rnd = ctx.random();
        int lo = Math.min(c.minHeight(), c.maxHeight());
        int hi = Math.max(c.minHeight(), c.maxHeight());
        int height = lo + rnd.nextInt(hi - lo + 1);
        boolean hollow = c.width() >= 7 && rnd.nextFloat() < c.hollowChance();
        return RedwoodShape.grow(ctx.level(), rnd, ctx.origin(), c.width(), height, hollow, true);
    }
}
