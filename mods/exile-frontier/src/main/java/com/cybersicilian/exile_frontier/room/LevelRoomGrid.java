package com.cybersicilian.exile_frontier.room;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the world for {@link RoomScan}. Doors are doors; full blocks, panes, bars, fences and walls are walls;
 * everything else (air, torches, carpets, beds, slabs) is open space a resident can stand in. Unloaded chunks
 * count as open, so a room that runs into one fails as not enclosed instead of loading chunks.
 */
public record LevelRoomGrid(LevelReader level) implements RoomGrid<BlockState> {
    @Override
    public Cell cellAt(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(pos)) {
            return Cell.OPEN;
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.DOORS)) {
            return Cell.DOOR;
        }
        if (state.isCollisionShapeFullBlock(level, pos)
                || state.getBlock() instanceof IronBarsBlock
                || state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock) {
            return Cell.WALL;
        }
        return Cell.OPEN;
    }

    @Override
    public BlockState stateAt(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(pos)) {
            return null;
        }
        BlockState state = level.getBlockState(pos);
        return state.isAir() ? null : state;
    }

    public static boolean isLight(BlockState state) {
        return state.getLightEmission() > 0;
    }

    public static boolean isBed(BlockState state) {
        return state.is(BlockTags.BEDS);
    }
}
