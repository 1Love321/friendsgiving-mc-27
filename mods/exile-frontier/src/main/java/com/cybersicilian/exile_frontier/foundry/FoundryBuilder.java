package com.cybersicilian.exile_frontier.foundry;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Builds the Sunken Foundry once, straight down from the world's center: a brick gatehouse on the surface, a
 * spiral stair around a central pillar, the Upper Hall (the bound Archivist), the Keeper's Hall, and the Descent
 * chamber at the bottom (the bound Mechanist and the Descent gate, the only way into the Nether).
 *
 * <p>It's placed in code rather than as a structure file so it always lands at (0, 0) and needs no art tools
 * yet. Halls are boxes of plain vanilla blocks in the pack's brass, copper and dark stone look; a proper build
 * replaces them later without changing the positions recorded in TownData.
 */
public final class FoundryBuilder {
    static final int SHAFT = 2;   // the spiral runs on the ring 2 blocks out from the pillar
    static final ResourceKey<LootTable> UPPER_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ExileFrontier.id("chests/foundry_upper"));
    static final ResourceKey<LootTable> LOWER_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ExileFrontier.id("chests/foundry_lower"));

    /** An open box inside the dungeon: interior from min to max, inclusive. */
    record Hall(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        boolean containsInterior(int x, int y, int z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }
    }

    /** What the builder made, for TownData and for placing the captives. */
    public record Layout(BlockPos archivist, BlockPos keeper, BlockPos mechanist, BlockPos descent) {
    }

    private final ServerLevel level;
    private final List<Hall> halls = new ArrayList<>();

    public FoundryBuilder(ServerLevel level) {
        this.level = level;
    }

    public Layout build() {
        int surface = Math.max(groundAt(0, 0), level.getSeaLevel());
        int upperFloor = Math.min(24, surface - 14);
        int keeperFloor = upperFloor - 28;
        int descentFloor = Math.max(level.getMinBuildHeight() + 8, keeperFloor - 24);

        gatehouse(surface);
        Hall upper = hall(upperFloor, 11, 8, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.WAXED_CUT_COPPER);
        Hall keeper = hall(keeperFloor, 13, 12, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE, Blocks.WAXED_COPPER_BLOCK);
        Hall descent = hall(descentFloor, 7, 7, Blocks.POLISHED_BLACKSTONE, Blocks.DEEPSLATE_BRICKS, Blocks.WAXED_OXIDIZED_CUT_COPPER);

        dressUpper(upper, upperFloor);
        dressKeeper(keeper, keeperFloor);
        BlockPos gate = dressDescent(descent, descentFloor);

        spiral(surface - 1, descentFloor);

        return new Layout(new BlockPos(0, upperFloor + 1, -9), new BlockPos(0, keeperFloor + 1, -8),
                new BlockPos(-6, descentFloor + 1, 0), gate);
    }

    /** The real ground at a column: the heightmap counts tree trunks and plants, so walk down past them. */
    private int groundAt(int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        while (y > level.getMinBuildHeight()) {
            BlockState below = level.getBlockState(new BlockPos(x, y - 1, z));
            if (below.isAir() || below.is(BlockTags.LOGS) || below.is(BlockTags.LEAVES) || below.canBeReplaced()
                    || below.is(BlockTags.FLOWERS) || below.is(BlockTags.SAPLINGS)) {
                y--;
            } else {
                break;
            }
        }
        return y - 1;
    }

    private void set(int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
    }

    private void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    private boolean inAnyHall(int x, int y, int z) {
        for (Hall h : halls) {
            if (h.containsInterior(x, y, z)) {
                return true;
            }
        }
        return false;
    }

    /** A brick gatehouse over the shaft, door to the south. */
    private void gatehouse(int y) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                // Clear trees over the plot, and fill down to the ground so it never stands on stilts.
                for (int dy = 1; dy <= 24; dy++) {
                    set(x, y + dy, z, Blocks.AIR);
                }
                for (int fy = y - 1; fy > level.getMinBuildHeight()
                        && level.getBlockState(new BlockPos(x, fy, z)).canBeReplaced(); fy--) {
                    set(x, fy, z, Blocks.STONE_BRICKS);
                }
                set(x, y, z, Math.abs(x) == 6 || Math.abs(z) == 6 ? Blocks.STONE_BRICKS : Blocks.BRICKS);
            }
        }
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                set(x, y, z, Blocks.BRICKS);
                boolean wall = Math.abs(x) == 5 || Math.abs(z) == 5;
                for (int dy = 1; dy <= 5; dy++) {
                    set(x, y + dy, z, wall ? Blocks.BRICKS : Blocks.AIR);
                }
                set(x, y + 6, z, Blocks.MUD_BRICKS);
            }
        }
        for (int dy = 1; dy <= 3; dy++) {
            set(0, y + dy, 5, Blocks.AIR);
            set(-1, y + dy, 5, Blocks.AIR);
            set(1, y + dy, 5, Blocks.AIR);
        }
        set(-2, y + 4, 4, Blocks.LANTERN.defaultBlockState());
        set(2, y + 4, 4, Blocks.LANTERN.defaultBlockState());
        set(-4, y + 1, -4, Blocks.BLAST_FURNACE);
        set(4, y + 1, -4, Blocks.BLAST_FURNACE);
    }

    /** A box hall centered on the shaft: half-width r, interior height h, floor at floorY. */
    private Hall hall(int floorY, int r, int h, Block floor, Block wall, Block trim) {
        for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
                boolean edge = Math.abs(x) == r + 1 || Math.abs(z) == r + 1;
                set(x, floorY, z, floor);
                set(x, floorY + h + 1, z, wall);
                for (int dy = 1; dy <= h; dy++) {
                    set(x, floorY + dy, z, edge ? wall : Blocks.AIR);
                }
            }
        }
        // Copper pillars at the corners and halfway along each wall.
        for (int[] p : new int[][]{{-r, -r}, {r, -r}, {-r, r}, {r, r}, {0, -r}, {0, r}, {-r, 0}, {r, 0}}) {
            for (int dy = 1; dy <= h; dy++) {
                set(p[0], floorY + dy, p[1], trim);
            }
            set(p[0], floorY + h, p[1], Blocks.LANTERN.defaultBlockState());
        }
        // Hanging lanterns on a grid, so halls read clearly without night vision.
        BlockState hanging = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int x = -r + 2; x <= r - 2; x += 4) {
            for (int z = -r + 2; z <= r - 2; z += 4) {
                if (Math.abs(x) > SHAFT + 1 || Math.abs(z) > SHAFT + 1) {
                    set(x, floorY + h, z, hanging);
                }
            }
        }
        Hall hall = new Hall(-r, floorY + 1, -r, r, floorY + h, r);
        halls.add(hall);
        return hall;
    }

    private void chest(int x, int y, int z, ResourceKey<LootTable> loot) {
        BlockPos pos = new BlockPos(x, y, z);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, level.random, pos, loot);
    }

    private void dressUpper(Hall h, int floorY) {
        for (int x = -8; x <= 8; x += 4) {
            set(x, floorY + 1, -10, Blocks.BLAST_FURNACE);
            set(x, floorY + 1, 10, Blocks.FURNACE);
        }
        // The Archivist's alcove: a lectern and a ring of iron bars he can't leave.
        set(0, floorY + 1, -10, Blocks.LECTERN);
        for (int x = -2; x <= 2; x++) {
            set(x, floorY + 1, -7, Blocks.IRON_BARS);
            set(x, floorY + 2, -7, Blocks.IRON_BARS);
        }
        set(0, floorY + 1, -7, Blocks.AIR);
        set(0, floorY + 2, -7, Blocks.AIR);
        chest(-9, floorY + 1, 6, UPPER_LOOT);
        chest(9, floorY + 1, 6, UPPER_LOOT);
    }

    private void dressKeeper(Hall h, int floorY) {
        // Cold casting channels: rows of magma under the floor's edge give heat and light without open lava.
        for (int x = -11; x <= 11; x++) {
            set(x, floorY, -11, Blocks.MAGMA_BLOCK);
            set(x, floorY, 11, Blocks.MAGMA_BLOCK);
        }
        for (int z = -11; z <= 11; z++) {
            set(-11, floorY, z, Blocks.MAGMA_BLOCK);
            set(11, floorY, z, Blocks.MAGMA_BLOCK);
        }
        // The Keeper's casting bench.
        set(0, floorY + 1, -12, Blocks.ANVIL);
        set(-1, floorY + 1, -12, Blocks.SMITHING_TABLE);
        set(1, floorY + 1, -12, Blocks.BLAST_FURNACE);
    }

    private BlockPos dressDescent(Hall h, int floorY) {
        // The Mechanist's cell on the west wall.
        for (int z = -2; z <= 2; z++) {
            for (int dy = 1; dy <= 3; dy++) {
                set(-5, floorY + dy, z, Blocks.IRON_BARS);
            }
        }
        chest(5, floorY + 1, -5, LOWER_LOOT);
        chest(5, floorY + 1, 5, LOWER_LOOT);
        // The Descent gate sits east of the stair, in a ring of crying obsidian.
        BlockPos gate = new BlockPos(5, floorY + 1, 0);
        for (int x = 4; x <= 6; x++) {
            for (int z = -1; z <= 1; z++) {
                set(x, floorY, z, Blocks.CRYING_OBSIDIAN);
            }
        }
        level.setBlock(gate, FrontierRegistries.DESCENT_GATE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        return gate;
    }

    /**
     * The stair: one solid step per block down, walking the ring around a central pillar. Outside the halls the
     * shaft gets walls; inside them it stands free.
     */
    private void spiral(int topY, int bottomY) {
        int[][] ring = ring();
        for (int y = topY; y >= bottomY; y--) {
            set(0, y, 0, Blocks.POLISHED_DEEPSLATE);
            for (int x = -SHAFT; x <= SHAFT; x++) {
                for (int z = -SHAFT; z <= SHAFT; z++) {
                    if (x != 0 || z != 0) {
                        set(x, y, z, Blocks.AIR);
                    }
                }
            }
            if (!inAnyHall(0, y, -SHAFT - 1) && !inAnyHall(0, y + 1, -SHAFT - 1)) {
                for (int x = -SHAFT - 1; x <= SHAFT + 1; x++) {
                    for (int z = -SHAFT - 1; z <= SHAFT + 1; z++) {
                        if (Math.abs(x) == SHAFT + 1 || Math.abs(z) == SHAFT + 1) {
                            set(x, y, z, Blocks.DEEPSLATE_BRICKS);
                        }
                    }
                }
            }
            if ((topY - y) % 8 == 0) {
                set(0, y + 1, 0, Blocks.LANTERN.defaultBlockState());
            }
        }
        for (int i = 0, y = topY; y >= bottomY; i++, y--) {
            int[] p = ring[i % ring.length];
            set(p[0], y, p[1], Blocks.POLISHED_DEEPSLATE);
        }
    }

    /** The 16 cells of the 5x5 ring around the pillar, in walking order. */
    static int[][] ring() {
        List<int[]> cells = new ArrayList<>();
        for (int x = -SHAFT; x < SHAFT; x++) cells.add(new int[]{x, -SHAFT});
        for (int z = -SHAFT; z < SHAFT; z++) cells.add(new int[]{SHAFT, z});
        for (int x = SHAFT; x > -SHAFT; x--) cells.add(new int[]{x, SHAFT});
        for (int z = SHAFT; z > -SHAFT; z--) cells.add(new int[]{-SHAFT, z});
        return cells.toArray(new int[0][]);
    }

    /** A sealed blackstone pocket in the Nether with the Ascent gate, so the Descent always lands somewhere safe. */
    public static BlockPos buildNetherLanding(ServerLevel nether, BlockPos at) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int dy = -1; dy <= 5; dy++) {
                    boolean shell = Math.abs(x) == 4 || Math.abs(z) == 4 || dy == -1 || dy == 5;
                    nether.setBlock(at.offset(x, dy, z), (shell ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.AIR)
                            .defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        // A doorway east, out into the Nether.
        for (int dy = 0; dy <= 2; dy++) {
            nether.setBlock(at.offset(4, dy, 0), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        nether.setBlock(at.offset(-2, 0, 0), FrontierRegistries.ASCENT_GATE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        nether.setBlock(at.offset(2, 3, 2), Blocks.SOUL_LANTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
        nether.setBlock(at.offset(-2, 3, -2), Blocks.SOUL_LANTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
        return at;
    }
}
