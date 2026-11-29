package com.cybersicilian.exile_wilderness.world.landmark;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Writes a landmark's blocks in local coordinates (x right, z forward, y up from the origin), rotated to the piece's
 * facing and clipped to the chunk being generated, so every chunk lays only its own share.
 */
public final class Placer {
    final WorldGenLevel level;
    final ChunkGenerator generator;
    final BoundingBox chunkBox;
    final BlockPos origin;
    final Direction facing;

    Placer(WorldGenLevel level, ChunkGenerator generator, BoundingBox chunkBox, BlockPos origin, Direction facing) {
        this.level = level;
        this.generator = generator;
        this.chunkBox = chunkBox;
        this.origin = origin;
        this.facing = facing;
    }

    public BlockPos world(int x, int y, int z) {
        return switch (facing) {
            case NORTH -> origin.offset(-x, y, -z);
            case EAST -> origin.offset(z, y, -x);
            case WEST -> origin.offset(-z, y, x);
            default -> origin.offset(x, y, z);
        };
    }

    /**
     * The generated ground height (first free block) under a local column, from the generator's noise, so every
     * chunk of a spread-out landmark (a pylon line) agrees on it whichever chunk is being built. Ignores what earlier
     * landmarks or features put there.
     */
    public int groundY(int x, int z) {
        BlockPos p = world(x, 0, z);
        return generator.getBaseHeight(p.getX(), p.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, level,
                level.getLevel().getChunkSource().randomState());
    }

    /** How deep water stands over the generated ground under a local column (0 on dry land). */
    public int waterOver(int x, int z) {
        BlockPos p = world(x, 0, z);
        RandomState rs = level.getLevel().getChunkSource().randomState();
        return generator.getBaseHeight(p.getX(), p.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, rs)
                - generator.getBaseHeight(p.getX(), p.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, level, rs);
    }

    /** A world-space horizontal vector (dx, dz) turned into this landmark's local frame. */
    public double[] local(double dx, double dz) {
        return switch (facing) {
            case NORTH -> new double[] {-dx, -dz};
            case EAST -> new double[] {-dz, dx};
            case WEST -> new double[] {dz, -dx};
            default -> new double[] {dx, dz};
        };
    }

    /** Spawns a creature standing at a local block (the flock in a fold), kept from despawning, if it's in this chunk. */
    public <T extends Mob> T spawn(EntityType<T> type, int x, int y, int z, RandomSource rnd) {
        BlockPos p = world(x, y, z);
        if (!chunkBox.isInside(p)) {
            return null;
        }
        T mob = type.create(level.getLevel());
        if (mob == null) {
            return null;
        }
        mob.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, rnd.nextFloat() * 360f, 0f);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(p), MobSpawnType.STRUCTURE, null);
        mob.setPersistenceRequired();
        level.addFreshEntityWithPassengers(mob);
        return mob;
    }

    /** A local direction (as if the landmark faced south) turned to the world. */
    public Direction turn(Direction local) {
        if (local.getAxis() == Direction.Axis.Y) {
            return local;
        }
        int steps = switch (facing) {
            case WEST -> 1;
            case NORTH -> 2;
            case EAST -> 3;
            default -> 0;
        };
        Direction d = local;
        for (int i = 0; i < steps; i++) {
            d = d.getClockWise();
        }
        return d;
    }

    public boolean inside(BlockPos p) {
        return chunkBox.isInside(p);
    }

    public void set(int x, int y, int z, BlockState s) {
        BlockPos p = world(x, y, z);
        if (chunkBox.isInside(p)) {
            level.setBlock(p, s, 2);
        }
    }

    public BlockState get(int x, int y, int z) {
        return level.getBlockState(world(x, y, z));
    }

    /** Fills from just under y down to the ground (or depth blocks), so a ruin on a slope stands on its own footing. */
    public void footing(int x, int y, int z, BlockState s, int depth) {
        for (int i = 1; i <= depth; i++) {
            BlockPos p = world(x, y - i, z);
            if (!chunkBox.isInside(p)) {
                continue;
            }
            BlockState here = level.getBlockState(p);
            if (!here.isAir() && !here.canBeReplaced() && here.getFluidState().isEmpty()) {
                return;
            }
            level.setBlock(p, s, 2);
        }
    }

    public void loot(int x, int y, int z, BlockState container, ResourceKey<LootTable> table, RandomSource rnd) {
        BlockPos p = world(x, y, z);
        if (chunkBox.isInside(p)) {
            level.setBlock(p, container, 2);
            RandomizableContainer.setBlockEntityLootTable(level, rnd, p, table);
        }
    }

    /** A block from another mod when it's installed, else the fallback (Create's brass, say). */
    public static BlockState modBlock(String id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(fallback).defaultBlockState();
    }

    public static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }
}
