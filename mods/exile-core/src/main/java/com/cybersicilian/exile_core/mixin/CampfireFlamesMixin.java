package com.cybersicilian.exile_core.mixin;

import com.cybersicilian.exile.rules.FireRules;
import com.cybersicilian.exile_core.food.campfire.CampfireFuel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The fuel left shows in the flames, with vanilla particles only (no new art): a roaring fire throws extra flames
 * and sparks, a steady one the odd flame, a fresh light just vanilla's, and a dying one only wisps of smoke and a
 * small flame or two over the embers. Client side (animateTick only runs there).
 */
@Mixin(CampfireBlock.class)
abstract class CampfireFlamesMixin {
    @Inject(method = "animateTick", at = @At("TAIL"))
    private void exile$flames(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!state.getValue(CampfireBlock.LIT) || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity be)) return;
        int band = FireRules.campfireBand(CampfireFuel.of(be).exile$fuel());
        double x = pos.getX() + 0.5, y = pos.getY() + 0.4, z = pos.getZ() + 0.5;
        switch (band) {
            case 3 -> {
                for (int i = 0; i < 3; i++) {
                    level.addParticle(ParticleTypes.FLAME, x + (random.nextDouble() - 0.5) * 0.5, y + random.nextDouble() * 0.3,
                            z + (random.nextDouble() - 0.5) * 0.5, 0, 0.02 + random.nextDouble() * 0.03, 0);
                }
                if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
            }
            case 2 -> {
                if (random.nextInt(2) == 0) {
                    level.addParticle(ParticleTypes.FLAME, x + (random.nextDouble() - 0.5) * 0.4, y + random.nextDouble() * 0.2,
                            z + (random.nextDouble() - 0.5) * 0.4, 0, 0.015, 0);
                }
            }
            case 0 -> {
                level.addParticle(ParticleTypes.SMOKE, x + (random.nextDouble() - 0.5) * 0.4, pos.getY() + 0.2,
                        z + (random.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
                if (random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.SMALL_FLAME, x + (random.nextDouble() - 0.5) * 0.3, pos.getY() + 0.15,
                            z + (random.nextDouble() - 0.5) * 0.3, 0, 0.005, 0);
                }
            }
            default -> { }
        }
    }
}
