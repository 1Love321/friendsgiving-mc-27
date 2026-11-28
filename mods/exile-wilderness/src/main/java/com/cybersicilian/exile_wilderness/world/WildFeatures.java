package com.cybersicilian.exile_wilderness.world;

import com.cybersicilian.exile_wilderness.ExileWilderness;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WildFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ExileWilderness.MODID);

    public static final DeferredHolder<Feature<?>, RedwoodFeature> REDWOOD = FEATURES.register("redwood", RedwoodFeature::new);

    private WildFeatures() {
    }
}
