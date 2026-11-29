package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.Stockpiles;
import com.cybersicilian.exile_core.api.StockpileAccess;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Exile Core's {@link StockpileAccess} (design bible: Storage). What is stored in a box is the blocks standing in
 * stockpiles there plus the items in item containers there (blocks in {@code #exile_core:items_only}: chests,
 * barrels, baskets, crates). Taking a block removes it from the world, top layer first; storing a block places it
 * in the lowest free stockpile cell, resting on the floor or on another block. Items go into the containers. Only
 * loaded positions are touched, only on the server, and stockpiles hold plain blocks: nothing with a block entity.
 */
public final class StockpileService implements StockpileAccess {
    public static final StockpileService INSTANCE = new StockpileService();

    private StockpileService() {}

    // --- stockpile blocks --------------------------------------------------------------------------------------

    /** How many items a stored block counts as: a double slab is two slabs. 0 when the cell holds nothing storable. */
    static int units(BlockState s) {
        // Air, liquids and anything with a block entity (a crate standing in the pile) are not stored blocks.
        if (s.isAir() || s.hasBlockEntity() || s.getBlock().asItem() == Items.AIR) return 0;
        if (s.hasProperty(BlockStateProperties.SLAB_TYPE) && s.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE) return 2;
        return 1;
    }

    static ItemStack itemOf(BlockState s) { return new ItemStack(s.getBlock().asItem()); }

    /** Counts the blocks standing in one stockpile, by item id. */
    public Map<ResourceLocation, Long> stockpileContents(Level level, Stockpiles.Area area) {
        Map<ResourceLocation, Long> out = new LinkedHashMap<>();
        for (Pos p : area.cellsIn(new Pos(area.minX(), area.y(), area.minZ()), new Pos(area.maxX(), area.topY(), area.maxZ()))) {
            BlockPos bp = StockpileData.block(p);
            if (!level.isLoaded(bp)) continue;
            BlockState s = level.getBlockState(bp);
            int n = units(s);
            if (n > 0) out.merge(BuiltInRegistries.ITEM.getKey(s.getBlock().asItem()), (long) n, Long::sum);
        }
        return out;
    }

    /** Whether a cell is taken up for the height rule: anything solid that a block could not simply replace. */
    static boolean occupied(BlockState s) { return !s.isAir() && !s.canBeReplaced(); }

    /** Whether the block at {@code bp} can be lifted off without leaving anything stored above it hanging. */
    private static boolean onTop(Level level, Stockpiles.Area area, BlockPos bp) {
        return bp.getY() >= area.topY() || !occupied(level.getBlockState(bp.above()));
    }

    /** What one stockpile holds, kind by kind, most first: the stake's view. Exposed kinds have one on top. */
    public List<StockpilePayloads.Entry> view(Level level, Stockpiles.Area area) {
        Map<Item, int[]> seen = new LinkedHashMap<>();   // [count, exposed]
        for (Pos p : area.cellsIn(new Pos(area.minX(), area.y(), area.minZ()), new Pos(area.maxX(), area.topY(), area.maxZ()))) {
            BlockPos bp = StockpileData.block(p);
            if (!level.isLoaded(bp)) continue;
            BlockState s = level.getBlockState(bp);
            int n = units(s);
            if (n == 0) continue;
            int[] e = seen.computeIfAbsent(s.getBlock().asItem(), k -> new int[2]);
            e[0] += n;
            if (onTop(level, area, bp)) e[1] = 1;
        }
        List<StockpilePayloads.Entry> out = new ArrayList<>();
        seen.forEach((item, e) -> out.add(new StockpilePayloads.Entry(new ItemStack(item), e[0], e[1] == 1)));
        out.sort((a, b) -> b.count() != a.count() ? Integer.compare(b.count(), a.count())
                : BuiltInRegistries.ITEM.getKey(a.item().getItem()).compareTo(BuiltInRegistries.ITEM.getKey(b.item().getItem())));
        return out;
    }

    /**
     * Lifts up to {@code amount} of {@code item} out of one stockpile, only from blocks with nothing stored on them,
     * top layer first, so nothing is left hanging. Removes them from the world; returns what was lifted.
     */
    public ItemStack takeFromTop(Level level, Stockpiles.Area area, Item item, int amount) {
        if (level.isClientSide() || amount <= 0) return ItemStack.EMPTY;
        amount = Math.min(amount, new ItemStack(item).getMaxStackSize());
        List<Pos> cells = area.cellsIn(new Pos(area.minX(), area.y(), area.minZ()), new Pos(area.maxX(), area.topY(), area.maxZ()));
        int count = 0;
        // Top down: lifting a block can uncover another of the same kind under it, which the same pass then reaches.
        for (int i = cells.size() - 1; i >= 0 && count < amount; i--) {
            BlockPos bp = StockpileData.block(cells.get(i));
            if (!level.isLoaded(bp)) continue;
            BlockState s = level.getBlockState(bp);
            int n = units(s);
            if (n == 0 || s.getBlock().asItem() != item || !onTop(level, area, bp)) continue;
            int want = Math.min(n, amount - count);
            count += want;
            if (want < n) level.setBlock(bp, s.setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM), Block.UPDATE_ALL);
            else level.setBlock(bp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        return count == 0 ? ItemStack.EMPTY : new ItemStack(item, count);
    }

    private static List<Stockpiles.Area> areas(Level level, BlockPos min, BlockPos max) {
        if (!(level instanceof ServerLevel sl)) return List.of();
        return StockpileData.get(sl).touching(min, max);
    }

    private static BlockPos lo(BlockPos a, BlockPos b) {
        return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
    }

    private static BlockPos hi(BlockPos a, BlockPos b) {
        return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    // --- item containers ---------------------------------------------------------------------------------------

    /** Item handlers of the items-only containers in the box; a double chest is read once, from one half. */
    private static List<IItemHandler> containers(Level level, BlockPos min, BlockPos max) {
        List<IItemHandler> out = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (!s.is(StorageRules.ITEMS_ONLY)) continue;
            if (s.hasProperty(BlockStateProperties.CHEST_TYPE) && s.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.LEFT) continue;
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, p.immutable(), null);
            if (h != null) out.add(h);
        }
        return out;
    }

    // --- StockpileAccess ---------------------------------------------------------------------------------------

    @Override
    public Map<ResourceLocation, Long> contents(Level level, BlockPos min, BlockPos max) {
        if (level.isClientSide()) return Map.of();
        BlockPos a = lo(min, max), b = hi(min, max);
        Map<ResourceLocation, Long> out = new LinkedHashMap<>();
        for (Stockpiles.Area area : areas(level, a, b)) {
            for (Pos p : area.cellsIn(StockpileData.pos(a), StockpileData.pos(b))) {
                BlockPos bp = StockpileData.block(p);
                if (!level.isLoaded(bp)) continue;
                BlockState s = level.getBlockState(bp);
                int n = units(s);
                if (n > 0) out.merge(BuiltInRegistries.ITEM.getKey(s.getBlock().asItem()), (long) n, Long::sum);
            }
        }
        for (IItemHandler h : containers(level, a, b)) {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack st = h.getStackInSlot(i);
                if (!st.isEmpty()) out.merge(BuiltInRegistries.ITEM.getKey(st.getItem()), (long) st.getCount(), Long::sum);
            }
        }
        return out;
    }

    @Override
    public ItemStack take(Level level, BlockPos min, BlockPos max, Predicate<ItemStack> filter, int amount, boolean simulate) {
        if (level.isClientSide() || amount <= 0) return ItemStack.EMPTY;
        BlockPos a = lo(min, max), b = hi(min, max);
        ItemStack kind = null;   // the first match fixes what is taken
        int count = 0;

        // Blocks first, from the top layer down.
        for (Stockpiles.Area area : areas(level, a, b)) {
            List<Pos> cells = area.cellsIn(StockpileData.pos(a), StockpileData.pos(b));
            for (int i = cells.size() - 1; i >= 0 && count < amount; i--) {
                BlockPos bp = StockpileData.block(cells.get(i));
                if (!level.isLoaded(bp)) continue;
                BlockState s = level.getBlockState(bp);
                int n = units(s);
                if (n == 0) continue;
                ItemStack here = itemOf(s);
                if (kind == null ? !filter.test(here) : !ItemStack.isSameItemSameComponents(kind, here)) continue;
                if (kind == null) {
                    kind = here;
                    amount = Math.min(amount, kind.getMaxStackSize());   // one stack at most
                }
                int want = Math.min(n, amount - count);
                count += want;
                if (simulate) continue;
                if (want < n) level.setBlock(bp, s.setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM), Block.UPDATE_ALL);
                else level.setBlock(bp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        // Then items from the containers.
        for (IItemHandler h : containers(level, a, b)) {
            for (int i = 0; i < h.getSlots() && count < amount; i++) {
                ItemStack st = h.getStackInSlot(i);
                if (st.isEmpty()) continue;
                if (kind == null ? !filter.test(st) : !ItemStack.isSameItemSameComponents(kind, st)) continue;
                if (kind == null) amount = Math.min(amount, st.getMaxStackSize());
                ItemStack got = h.extractItem(i, amount - count, simulate);
                if (got.isEmpty()) continue;
                if (kind == null) kind = got.copyWithCount(1);
                count += got.getCount();
            }
        }
        return kind == null || count == 0 ? ItemStack.EMPTY : kind.copyWithCount(count);
    }

    @Override
    public ItemStack put(Level level, BlockPos min, BlockPos max, ItemStack stack, boolean simulate) {
        if (level.isClientSide() || stack.isEmpty()) return stack;
        BlockPos a = lo(min, max), b = hi(min, max);
        ItemStack left = stack.copy();

        Item item = left.getItem();
        if (item instanceof BlockItem bi && !(bi.getBlock() instanceof EntityBlock)) {
            BlockState place = bi.getBlock().defaultBlockState();
            Set<BlockPos> filled = new HashSet<>();
            for (Stockpiles.Area area : areas(level, a, b)) {
                for (Pos p : area.cellsIn(StockpileData.pos(a), StockpileData.pos(b))) {
                    if (left.isEmpty()) break;
                    BlockPos bp = StockpileData.block(p);
                    if (!level.isLoaded(bp) || !level.getBlockState(bp).canBeReplaced()) continue;
                    BlockPos below = bp.below();
                    boolean resting = p.y() == area.y() || filled.contains(below) || !level.getBlockState(below).isAir();
                    if (!resting || !place.canSurvive(level, bp)) continue;
                    filled.add(bp);
                    left.shrink(1);
                    if (!simulate) level.setBlock(bp, place, Block.UPDATE_ALL);
                }
            }
        }

        for (IItemHandler h : containers(level, a, b)) {
            if (left.isEmpty()) break;
            left = ItemHandlerHelper.insertItemStacked(h, left, simulate);
        }
        return left;
    }
}
