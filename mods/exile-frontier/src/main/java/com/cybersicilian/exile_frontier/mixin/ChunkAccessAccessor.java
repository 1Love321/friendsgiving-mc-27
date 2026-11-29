package com.cybersicilian.exile_frontier.mixin;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The block entity tags a chunk keeps until something asks for them; the Foundry builder drops stale ones. */
@Mixin(ChunkAccess.class)
public interface ChunkAccessAccessor {
    @Accessor("pendingBlockEntities")
    Map<BlockPos, CompoundTag> exileFrontier$pendingBlockEntities();
}
