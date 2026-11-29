package com.cybersicilian.exile_core.mixin;

import com.cybersicilian.exile.rules.CampRules;
import com.cybersicilian.exile_core.food.campfire.CampWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rain and snow put out an uncovered campfire (Design tab, By hand: Fire; "a covered firepit is the first reason to
 * build a roof"). Checked every two seconds on a lit campfire's server tick.
 */
@Mixin(CampfireBlockEntity.class)
abstract class CampfireRainMixin {
    @Inject(method = "cookTick", at = @At("HEAD"), cancellable = true)
    private static void exile$rain(Level level, BlockPos pos, BlockState state, CampfireBlockEntity campfire, CallbackInfo ci) {
        if (level.isClientSide() || Math.floorMod(level.getGameTime() + pos.asLong(), (long) CampRules.FIRE_CHECK_TICKS) != 0) return;
        if (!state.hasProperty(CampfireBlock.LIT) || !state.getValue(CampfireBlock.LIT)) return;
        if (!CampRules.dousesFire(CampWeather.wetFromSky(level, pos), true, level.random.nextDouble())) return;
        CampfireBlock.dowse(null, level, pos, state);
        level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.0f);
        ci.cancel();
    }
}
