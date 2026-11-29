package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.Stockpiles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Every stockpile in one dimension, saved with the level ({@code data/exile_core_stockpiles.dat}). */
public final class StockpileData extends SavedData {
    private static final String NAME = "exile_core_stockpiles";
    private static final Factory<StockpileData> FACTORY = new Factory<>(StockpileData::new, StockpileData::load);

    private final List<Stockpiles.Area> areas = new ArrayList<>();
    private final Map<Long, Stockpiles.Area> byStake = new HashMap<>();

    public static StockpileData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    public static Pos pos(BlockPos p) { return new Pos(p.getX(), p.getY(), p.getZ()); }

    public static BlockPos block(Pos p) { return new BlockPos(p.x(), p.y(), p.z()); }

    public List<Stockpiles.Area> all() { return List.copyOf(areas); }

    @Nullable
    public Stockpiles.Area byStake(BlockPos stake) { return byStake.get(stake.asLong()); }

    public void add(Stockpiles.Area area) {
        areas.add(area);
        byStake.put(block(area.stakeA()).asLong(), area);
        byStake.put(block(area.stakeB()).asLong(), area);
        setDirty();
    }

    /** Forgets the stockpile this stake marks; returns it, or null. The blocks stay where they are. */
    @Nullable
    public Stockpiles.Area removeByStake(BlockPos stake) {
        Stockpiles.Area a = byStake.get(stake.asLong());
        if (a == null) return null;
        areas.remove(a);
        byStake.remove(block(a.stakeA()).asLong());
        byStake.remove(block(a.stakeB()).asLong());
        setDirty();
        return a;
    }

    /** Stockpiles whose volume touches the box from {@code min} to {@code max}, inclusive. */
    public List<Stockpiles.Area> touching(BlockPos min, BlockPos max) {
        Pos lo = pos(min), hi = pos(max);
        List<Stockpiles.Area> out = new ArrayList<>();
        for (Stockpiles.Area a : areas) if (a.touches(lo, hi)) out.add(a);
        return out;
    }

    @Nullable
    public Stockpiles.Area containing(BlockPos p) {
        for (Stockpiles.Area a : areas) if (a.holds(p.getX(), p.getY(), p.getZ())) return a;
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Stockpiles.Area a : areas) {
            CompoundTag t = new CompoundTag();
            t.putLong("a", block(a.stakeA()).asLong());
            t.putLong("b", block(a.stakeB()).asLong());
            t.putInt("h", a.height());
            list.add(t);
        }
        tag.put("stockpiles", list);
        return tag;
    }

    private static StockpileData load(CompoundTag tag, HolderLookup.Provider registries) {
        StockpileData d = new StockpileData();
        ListTag list = tag.getList("stockpiles", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            d.add(Stockpiles.Area.between(pos(BlockPos.of(t.getLong("a"))), pos(BlockPos.of(t.getLong("b"))), Math.max(1, t.getInt("h"))));
        }
        d.setDirty(false);
        return d;
    }
}
