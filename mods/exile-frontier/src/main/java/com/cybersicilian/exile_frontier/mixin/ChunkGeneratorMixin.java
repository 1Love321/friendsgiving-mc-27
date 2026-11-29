package com.cybersicilian.exile_frontier.mixin;

import com.cybersicilian.exile_frontier.foundry.FoundryClearing;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Refuses structure starts in the Sunken Foundry's clearing; the rules are {@link FoundryClearing}'s. */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true)
    private void exileFrontier$keepClear(CallbackInfoReturnable<Boolean> cir,
                                         @Local(argsOnly = true) StructureSet.StructureSelectionEntry entry,
                                         @Local(argsOnly = true) ChunkPos chunk) {
        if (FoundryClearing.refuses((ChunkGenerator) (Object) this, entry.structure(), chunk)) {
            cir.setReturnValue(false);
        }
    }
}
