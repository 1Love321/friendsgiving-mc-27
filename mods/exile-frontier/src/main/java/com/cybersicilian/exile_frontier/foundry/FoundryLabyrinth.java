package com.cybersicilian.exile_frontier.foundry;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.registry.FrontierRegistries;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * The Sunken Foundry's labyrinth: a maze on each of four levels around the central halls, explored over time.
 *
 * <p>Each level is an 11x11 grid of cells ten blocks apart (about 110 blocks across). The middle 3x3 cells belong
 * to the hall and the shaft. The rest are rooms joined by three-wide corridors: a random spanning tree plus a
 * few extra loops, so there are branches, dead ends and more than one way round. Rooms are plain, loot, hazard
 * (a lava crossing, a web tangle, a collapse), themed to their level, or a vault that needs a Cast Key. Pairs of
 * side stairwells join each level to the next. The stairwells to the Deep level are sealed until the Foundry
 * Keeper falls, like the main stair.
 */
final class FoundryLabyrinth {
    enum Theme { ARCHIVE, WORKS, FORGE, DEEP }

    enum Kind { PLAIN, LOOT, LAVA, WEBS, COLLAPSE, THEMED, VAULT, STAIR }

    static final int N = 5;        // cells run from -N to N on each axis
    static final int PITCH = 10;   // blocks between cell centers
    static final int ROOM = 3;     // room interior half-width (7x7)
    static final ResourceKey<LootTable> VAULT_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ExileFrontier.id("chests/foundry_vault"));

    record Level(int floor, int hallRadius, FoundryBuilder.Style style, Theme theme, ResourceKey<LootTable> loot) {
    }

    record Cell(int i, int j) {
        int x() {
            return i * PITCH;
        }

        int z() {
            return j * PITCH;
        }

        boolean center() {
            return Math.abs(i) <= 1 && Math.abs(j) <= 1;
        }
    }

    private static final Cell HALL = new Cell(0, 0);

    private final FoundryBuilder b;
    private final ServerLevel level;
    private final long seed;
    private final List<Level> levels = new ArrayList<>();
    private final List<BlockPos> seals = new ArrayList<>();

    FoundryLabyrinth(FoundryBuilder builder, ServerLevel level, long seed) {
        this.b = builder;
        this.level = level;
        this.seed = seed;
    }

    void addLevel(int floor, int hallRadius, FoundryBuilder.Style style, Theme theme, ResourceKey<LootTable> loot) {
        levels.add(new Level(floor, hallRadius, style, theme, loot));
    }

    List<BlockPos> seals() {
        return seals;
    }

    void build() {
        Random rng = new Random(seed ^ 0x1AB7_217EL);
        // Pick the stairwells first: two per pair of levels, never reusing a cell on a level.
        List<Set<Cell>> used = new ArrayList<>();
        levels.forEach(l -> used.add(new HashSet<>()));
        List<Cell[]> wells = new ArrayList<>();
        for (int li = 0; li + 1 < levels.size(); li++) {
            Cell[] pair = new Cell[2];
            for (int n = 0; n < 2; n++) {
                Cell c;
                do {
                    c = new Cell(rng.nextInt(2 * N + 1) - N, rng.nextInt(2 * N + 1) - N);
                } while (Math.max(Math.abs(c.i()), Math.abs(c.j())) < 3 || used.get(li).contains(c)
                        || used.get(li + 1).contains(c));
                used.get(li).add(c);
                used.get(li + 1).add(c);
                pair[n] = c;
            }
            wells.add(pair);
        }
        for (int li = 0; li < levels.size(); li++) {
            buildLevel(levels.get(li), new Random(seed ^ (li * 0x9E37L)), used.get(li));
        }
        for (int li = 0; li < wells.size(); li++) {
            boolean sealed = levels.get(li + 1).theme() == Theme.DEEP;
            for (Cell c : wells.get(li)) {
                stairwell(c, levels.get(li), levels.get(li + 1), sealed);
            }
        }
    }

    // ---- one level -----------------------------------------------------------------------------------------

    private void buildLevel(Level lv, Random rng, Set<Cell> stairCells) {
        int f = lv.floor();
        int span = N * PITCH + ROOM + 2;
        // Solid rock for the whole level band, except the halls: the maze is carved out of it.
        for (int x = -span; x <= span; x++) {
            for (int z = -span; z <= span; z++) {
                for (int y = f - 1; y <= f + 7; y++) {
                    if (!b.inHallShell(x, y, z)) {
                        b.mix(x, y, z, lv.style().wall());
                    }
                }
            }
        }

        Map<Cell, Set<Cell>> links = maze(rng);
        Set<List<Cell>> done = new HashSet<>();
        for (Map.Entry<Cell, Set<Cell>> e : links.entrySet()) {
            Cell a = e.getKey();
            for (Cell other : e.getValue()) {
                if (!done.add(List.of(a, other)) || !done.add(List.of(other, a))) {
                    continue;
                }
                if (a == HALL || other == HALL) {
                    hallDoor(lv, a == HALL ? other : a);
                } else {
                    corridor(lv, a, other);
                }
            }
        }
        for (Cell c : links.keySet()) {
            if (c == HALL) {
                continue;
            }
            Set<Cell> exits = links.get(c);
            Kind kind = stairCells.contains(c) ? Kind.STAIR : pickKind(c, exits.size(), rng);
            room(lv, c, kind, exits);
        }
    }

    /** A random spanning tree over the cells (the hall counts as one node) plus a few extra loops. */
    private Map<Cell, Set<Cell>> maze(Random rng) {
        Map<Cell, Set<Cell>> links = new HashMap<>();
        List<Cell> all = new ArrayList<>();
        for (int i = -N; i <= N; i++) {
            for (int j = -N; j <= N; j++) {
                Cell c = new Cell(i, j);
                if (!c.center()) {
                    all.add(c);
                    links.put(c, new HashSet<>());
                }
            }
        }
        links.put(HALL, new HashSet<>());
        Set<Cell> seen = new HashSet<>();
        Deque<Cell> stack = new ArrayDeque<>();
        stack.push(HALL);
        seen.add(HALL);
        while (!stack.isEmpty()) {
            Cell cur = stack.peek();
            List<Cell> next = new ArrayList<>();
            for (Cell n : neighbours(cur)) {
                if (!seen.contains(n)) {
                    next.add(n);
                }
            }
            if (next.isEmpty()) {
                stack.pop();
                continue;
            }
            Cell n = next.get(rng.nextInt(next.size()));
            link(links, cur, n);
            seen.add(n);
            stack.push(n);
        }
        // The hall always has at least two ways out, and the maze gets some loops.
        List<Cell> entries = new ArrayList<>(neighbours(HALL));
        Collections.shuffle(entries, rng);
        link(links, HALL, entries.get(0));
        link(links, HALL, entries.get(1));
        for (Cell c : all) {
            for (Cell n : neighbours(c)) {
                if (n != HALL && !links.get(c).contains(n) && rng.nextInt(100) < 9) {
                    link(links, c, n);
                }
            }
        }
        return links;
    }

    private static void link(Map<Cell, Set<Cell>> links, Cell a, Cell b) {
        links.get(a).add(b);
        links.get(b).add(a);
    }

    private static List<Cell> neighbours(Cell c) {
        List<Cell> out = new ArrayList<>();
        if (c == HALL) {
            out.add(new Cell(2, 0));
            out.add(new Cell(-2, 0));
            out.add(new Cell(0, 2));
            out.add(new Cell(0, -2));
            return out;
        }
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            Cell n = new Cell(c.i() + d[0], c.j() + d[1]);
            if (Math.abs(n.i()) > N || Math.abs(n.j()) > N) {
                continue;
            }
            if (n.center()) {
                if ((c.i() == 0 || c.j() == 0) && Math.max(Math.abs(c.i()), Math.abs(c.j())) == 2) {
                    out.add(HALL);
                }
                continue;
            }
            out.add(n);
        }
        return out;
    }

    private Kind pickKind(Cell c, int exits, Random rng) {
        int roll = rng.nextInt(100);
        if (exits == 1) {
            return roll < 35 ? Kind.VAULT : roll < 80 ? Kind.LOOT : Kind.THEMED;
        }
        if (roll < 46) return Kind.PLAIN;
        if (roll < 56) return Kind.LOOT;
        if (roll < 65) return Kind.LAVA;
        if (roll < 74) return Kind.WEBS;
        if (roll < 83) return Kind.COLLAPSE;
        return Kind.THEMED;
    }

    // ---- carving -------------------------------------------------------------------------------------------

    private void floorAt(Level lv, int x, int z) {
        b.set(x, lv.floor(), z, ((x + z) & 1) == 0 ? lv.style().floorA() : lv.style().floorB());
    }

    /** A three-wide, four-high corridor between two cell centers, with trim down the middle. */
    private void corridor(Level lv, Cell a, Cell c) {
        int f = lv.floor();
        int x0 = Math.min(a.x(), c.x()), x1 = Math.max(a.x(), c.x());
        int z0 = Math.min(a.z(), c.z()), z1 = Math.max(a.z(), c.z());
        boolean alongX = a.z() == c.z();
        Block trim = FoundryPalette.copperTrim(lv.style().depth());
        for (int x = x0 - (alongX ? 0 : 1); x <= x1 + (alongX ? 0 : 1); x++) {
            for (int z = z0 - (alongX ? 1 : 0); z <= z1 + (alongX ? 1 : 0); z++) {
                boolean mid = alongX ? z == a.z() : x == a.x();
                if (mid && Math.floorMod(alongX ? x : z, 3) == 0) {
                    b.set(x, f, z, trim);
                } else {
                    floorAt(lv, x, z);
                }
                for (int y = f + 1; y <= f + 4; y++) {
                    b.set(x, y, z, Blocks.AIR);
                }
                b.set(x, f + 5, z, lv.style().floorB());
            }
        }
        // A lantern on a chain halfway, so corridors read without being bright.
        int mx = (a.x() + c.x()) / 2, mz = (a.z() + c.z()) / 2;
        b.set(mx, f + 4, mz, FoundryBuilder.hanging(lv.style().hangingLight()));
    }

    /** The doorway from a hall out to its first maze cell, through the hall's two-thick wall. */
    private void hallDoor(Level lv, Cell room) {
        int f = lv.floor();
        int r = lv.hallRadius();
        int sx = Integer.signum(room.x()), sz = Integer.signum(room.z());
        for (int d = r + 1; d <= Math.max(Math.abs(room.x()), Math.abs(room.z())); d++) {
            for (int w = -1; w <= 1; w++) {
                int x = sx != 0 ? sx * d : w;
                int z = sz != 0 ? sz * d : w;
                floorAt(lv, x, z);
                for (int y = f + 1; y <= f + 4; y++) {
                    b.set(x, y, z, Blocks.AIR);
                }
            }
        }
    }

    /** A 7x7 room, five high, dressed by kind. */
    private void room(Level lv, Cell c, Kind kind, Set<Cell> exits) {
        int f = lv.floor();
        int cx = c.x(), cz = c.z();
        for (int x = cx - ROOM; x <= cx + ROOM; x++) {
            for (int z = cz - ROOM; z <= cz + ROOM; z++) {
                floorAt(lv, x, z);
                for (int y = f + 1; y <= f + 5; y++) {
                    b.set(x, y, z, Blocks.AIR);
                }
            }
        }
        // Corner pillars with copper capitals.
        Block trim = FoundryPalette.copperTrim(lv.style().depth());
        for (int[] p : new int[][]{{-ROOM, -ROOM}, {ROOM, -ROOM}, {-ROOM, ROOM}, {ROOM, ROOM}}) {
            b.set(cx + p[0], f + 1, cz + p[1], lv.style().base());
            for (int y = f + 2; y <= f + 4; y++) {
                b.set(cx + p[0], y, cz + p[1], Blocks.POLISHED_DEEPSLATE);
            }
            b.set(cx + p[0], f + 5, cz + p[1], trim);
        }
        if (kind != Kind.STAIR) {
            b.set(cx, f + 5, cz, Blocks.CHAIN);
            b.set(cx, f + 4, cz, FoundryBuilder.hanging(lv.style().hangingLight()));
        }
        switch (kind) {
            case PLAIN -> plain(lv, cx, cz);
            case LOOT -> loot(lv, cx, cz, lv.loot());
            case LAVA -> lava(lv, cx, cz, exits, c);
            case WEBS -> webs(lv, cx, cz);
            case COLLAPSE -> collapse(lv, cx, cz);
            case THEMED -> themed(lv, cx, cz);
            case VAULT -> vault(lv, c, exits);
            case STAIR -> { }
        }
    }

    private void plain(Level lv, int cx, int cz) {
        int f = lv.floor();
        if (b.chance(cx, f, cz, 2)) {
            b.set(cx - 2, f + 1, cz + 2, Blocks.BARREL);
        }
        if (b.chance(cx, f + 1, cz, 2)) {
            b.set(cx + 2, f + 1, cz - 2, Blocks.COBWEB);
        }
        if (b.chance(cx, f + 2, cz, 3)) {
            b.set(cx + 2, f + 1, cz + 2, Blocks.DECORATED_POT);
        }
    }

    private void loot(Level lv, int cx, int cz, ResourceKey<LootTable> table) {
        int f = lv.floor();
        b.chest(cx, f + 1, cz - 2, table);
        b.set(cx - 1, f + 1, cz - 2, FoundryBuilder.candles(2));
        b.set(cx + 1, f + 1, cz - 2, Blocks.BARREL);
        b.set(cx - 2, f + 1, cz + 2, Blocks.DECORATED_POT);
    }

    /** Lava across the floor with a one-wide bridge joining every exit through the middle. */
    private void lava(Level lv, int cx, int cz, Set<Cell> exits, Cell c) {
        int f = lv.floor();
        for (int x = cx - ROOM + 1; x <= cx + ROOM - 1; x++) {
            for (int z = cz - ROOM + 1; z <= cz + ROOM - 1; z++) {
                b.set(x, f - 1, z, Blocks.BLACKSTONE);
                b.set(x, f, z, Blocks.LAVA);
            }
        }
        b.set(cx, f, cz, Blocks.POLISHED_BLACKSTONE_BRICKS);
        for (Cell e : exits) {
            int dx = Integer.signum(e == HALL ? -c.x() : e.x() - c.x());
            int dz = Integer.signum(e == HALL ? -c.z() : e.z() - c.z());
            for (int s = 1; s <= ROOM; s++) {
                b.set(cx + dx * s, f, cz + dz * s, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState()
                        .setValue(SlabBlock.TYPE, SlabType.DOUBLE));
            }
        }
    }

    private void webs(Level lv, int cx, int cz) {
        int f = lv.floor();
        for (int x = cx - ROOM + 1; x <= cx + ROOM - 1; x++) {
            for (int z = cz - ROOM + 1; z <= cz + ROOM - 1; z++) {
                for (int y = f + 1; y <= f + 3; y++) {
                    if (b.chance(x, y, z, 3)) {
                        b.set(x, y, z, Blocks.COBWEB);
                    }
                }
            }
        }
    }

    /** A collapsed room: rubble heaps and stalactites that drop on whoever walks under them. */
    private void collapse(Level lv, int cx, int cz) {
        int f = lv.floor();
        for (int x = cx - ROOM + 1; x <= cx + ROOM - 1; x++) {
            for (int z = cz - ROOM + 1; z <= cz + ROOM - 1; z++) {
                if (b.chance(x, f, z, 4)) {
                    b.mix(x, f + 1, z, FoundryPalette.RUBBLE);
                    if (b.chance(x, f + 1, z, 2)) {
                        b.mix(x, f + 2, z, FoundryPalette.RUBBLE);
                    }
                } else if (b.chance(x, f + 5, z, 5)) {
                    b.set(x, f + 5, z, Blocks.POINTED_DRIPSTONE.defaultBlockState()
                            .setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN)
                            .setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP));
                }
            }
        }
    }

    private void themed(Level lv, int cx, int cz) {
        int f = lv.floor();
        switch (lv.theme()) {
            case ARCHIVE -> {
                for (int x = cx - 2; x <= cx + 2; x++) {
                    for (int y = f + 1; y <= f + 3; y++) {
                        b.set(x, y, cz - ROOM, b.chance(x, y, cz, 3) ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF);
                    }
                }
                b.set(cx, f + 1, cz + 1, Blocks.LECTERN);
                b.set(cx + 2, f + 1, cz + 2, FoundryBuilder.candles(3));
            }
            case WORKS -> {
                for (int z = cz - 2; z <= cz + 2; z++) {
                    b.set(cx - ROOM, f + 2, z, FoundryPalette.copperGrate(lv.style().depth()));
                    b.set(cx + ROOM, f + 2, z, FoundryPalette.copperGrate(lv.style().depth()));
                }
                b.set(cx - 2, f + 1, cz - 2, Blocks.CRAFTER);
                b.set(cx + 2, f + 1, cz - 2, Blocks.STONECUTTER);
                b.set(cx, f + 1, cz + 2, Blocks.GRINDSTONE);
            }
            case FORGE -> {
                b.set(cx - 2, f + 1, cz - 2, Blocks.LAVA_CAULDRON);
                b.set(cx + 2, f + 1, cz - 2, Blocks.ANVIL);
                b.set(cx - 2, f + 1, cz + 2, Blocks.BLAST_FURNACE);
                b.set(cx + 2, f + 1, cz + 2, Blocks.WATER_CAULDRON);
            }
            case DEEP -> {
                for (int[] p : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
                    b.set(cx + p[0], f, cz + p[1], Blocks.AMETHYST_BLOCK);
                    b.set(cx + p[0], f + 1, cz + p[1], Blocks.AMETHYST_CLUSTER);
                }
                b.set(cx, f + 1, cz, Blocks.SOUL_CAMPFIRE);
            }
        }
    }

    /** A dead-end vault: Cast Lock bars across its only way in, two good chests inside. */
    private void vault(Level lv, Cell c, Set<Cell> exits) {
        int f = lv.floor();
        int cx = c.x(), cz = c.z();
        b.chest(cx - 1, f + 1, cz, VAULT_LOOT);
        b.chest(cx + 1, f + 1, cz, VAULT_LOOT);
        b.set(cx, f + 1, cz, Blocks.GILDED_BLACKSTONE);
        for (Cell e : exits) {
            int dx = Integer.signum(e == HALL ? -c.x() : e.x() - c.x());
            int dz = Integer.signum(e == HALL ? -c.z() : e.z() - c.z());
            int d = ROOM + 1;
            for (int w = -1; w <= 1; w++) {
                for (int y = f + 1; y <= f + 4; y++) {
                    int x = cx + dx * d + (dx == 0 ? w : 0);
                    int z = cz + dz * d + (dz == 0 ? w : 0);
                    b.set(x, y, z, FrontierRegistries.CAST_LOCK.get().defaultBlockState());
                }
            }
        }
    }

    // ---- stairwells ----------------------------------------------------------------------------------------

    /**
     * A side stair from one level's room down to the next level's room in the same cell: steps round a 3x3
     * core, walled between the levels, railed at the top. Sealed ones get Keeper's Seal over two steps.
     */
    private void stairwell(Cell c, Level top, Level bottom, boolean sealed) {
        int cx = c.x(), cz = c.z();
        int topY = top.floor(), bottomY = bottom.floor();
        int[][] ring = FoundryBuilder.ring();
        for (int y = topY; y > bottomY; y--) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    boolean core = Math.abs(x) <= 1 && Math.abs(z) <= 1;
                    boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
                    boolean inBand = y > bottomY && y <= bottomY + 5;
                    if (core) {
                        b.set(cx + x, y, cz + z, Blocks.DEEPSLATE_BRICKS);
                    } else if (wall) {
                        if (!inBand && y < topY) {
                            b.mix(cx + x, y, cz + z, top.style().wall());
                        }
                    } else {
                        b.set(cx + x, y, cz + z, Blocks.AIR);
                    }
                }
            }
        }
        int steps = topY - bottomY;
        for (int i = 0; i < steps; i++) {
            int y = topY - i;
            int[] p = ring[i % ring.length];
            int[] prev = ring[Math.floorMod(i - 1, ring.length)];
            Direction up = Direction.fromDelta(prev[0] - p[0], 0, prev[1] - p[1]);
            b.set(cx + p[0], y, cz + p[1], up == null ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                    : FoundryBuilder.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, up, false));
            if (y - 1 > bottomY) {
                b.set(cx + p[0], y - 1, cz + p[1], Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState()
                        .setValue(SlabBlock.TYPE, SlabType.TOP));
            }
        }
        // A rail round the opening at the top, open beside the first step.
        int[] start = ring[0];
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if ((Math.abs(x) == 2 || Math.abs(z) == 2)
                        && Math.max(Math.abs(x - start[0]), Math.abs(z - start[1])) > 1
                        && Math.max(Math.abs(x - ring[1][0]), Math.abs(z - ring[1][1])) > 1) {
                    BlockState rail = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState();
                    b.set(cx + x, topY + 1, cz + z, rail);
                }
            }
        }
        b.set(cx, topY + 1, cz, Blocks.LANTERN.defaultBlockState());
        if (sealed) {
            int k = 3;
            int sy = topY - k;
            int[] c0 = ring[k], c1 = ring[k + 1];
            for (BlockPos p : List.of(new BlockPos(cx + c0[0], sy + 1, cz + c0[1]),
                    new BlockPos(cx + c0[0], sy + 2, cz + c0[1]), new BlockPos(cx + c1[0], sy, cz + c1[1]),
                    new BlockPos(cx + c1[0], sy + 1, cz + c1[1]))) {
                level.setBlock(p, FrontierRegistries.KEEPER_SEAL.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                seals.add(p);
            }
        }
    }
}
