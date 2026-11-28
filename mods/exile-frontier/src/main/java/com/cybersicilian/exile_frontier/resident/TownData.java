package com.cybersicilian.exile_frontier.resident;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * World-wide Frontier state, saved with the overworld: registered rooms and who lives in each, residents who are
 * here or waiting to come back, and world flags such as which bosses have fallen.
 */
public final class TownData extends SavedData {
    private static final String NAME = "exile_frontier_town";
    /** Ticks a resident stays away after dying: one full day. */
    public static final long RETURN_DELAY = 24000L;

    /** Room anchor (a position inside the room) to the resident living there, or "" when free. */
    final Map<Long, String> rooms = new HashMap<>();
    /** Resident id to their entity. */
    final Map<String, UUID> present = new HashMap<>();
    /** Resident id to the game time they may return. */
    final Map<String, Long> returnsAt = new HashMap<>();
    final Set<String> flags = new HashSet<>();
    long lastDay = -1;
    long lastArrivalDay = -1;

    // The Sunken Foundry (built once, at the world's center) and the Descent.
    private boolean foundryBuilt;
    private long keeperPos;
    private long descentPos;
    private long netherLanding;
    /** Keeper's Seal blocks still standing, broken when the Keeper falls. */
    private final java.util.List<Long> seals = new java.util.ArrayList<>();
    /** The Foundry's vertical extent, for its spawns. */
    private int foundryTop;
    private int foundryBottom;

    public static TownData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TownData::new, TownData::load, null), NAME);
    }

    public boolean hasFlag(String flag) {
        return flags.contains(flag);
    }

    public void setFlag(String flag) {
        if (flags.add(flag)) {
            setDirty();
        }
    }

    public boolean isPresent(String resident) {
        return present.containsKey(resident);
    }

    public boolean isAway(String resident, long gameTime) {
        Long until = returnsAt.get(resident);
        return until != null && gameTime < until;
    }

    public boolean foundryBuilt() {
        return foundryBuilt;
    }

    public void recordFoundry(BlockPos keeper, BlockPos descent) {
        foundryBuilt = true;
        keeperPos = keeper.asLong();
        descentPos = descent.asLong();
        setDirty();
    }

    public void recordSeals(java.util.List<BlockPos> positions, int top, int bottom) {
        positions.forEach(p -> seals.add(p.asLong()));
        foundryTop = top;
        foundryBottom = bottom;
        setDirty();
    }

    /** Returns and forgets the seal positions. */
    public java.util.List<BlockPos> takeSeals() {
        java.util.List<BlockPos> out = seals.stream().map(BlockPos::of).toList();
        seals.clear();
        setDirty();
        return out;
    }

    public int foundryTop() {
        return foundryTop;
    }

    public int foundryBottom() {
        return foundryBottom;
    }

    public BlockPos keeperPos() {
        return BlockPos.of(keeperPos);
    }

    public BlockPos descentPos() {
        return BlockPos.of(descentPos);
    }

    /** Where the Descent lets you out in the Nether, or null before the landing is built. */
    public BlockPos netherLanding() {
        return netherLanding == 0L ? null : BlockPos.of(netherLanding);
    }

    public void recordNetherLanding(BlockPos landing) {
        netherLanding = landing.asLong();
        setDirty();
    }

    void addRoom(BlockPos anchor) {
        rooms.putIfAbsent(anchor.asLong(), "");
        setDirty();
    }

    void removeRoom(long anchor) {
        // A resident living there stays in the world without a home (rehoming is a Commons job).
        rooms.remove(anchor);
        setDirty();
    }

    void arrived(String resident, UUID entity, BlockPos anchor) {
        present.put(resident, entity);
        returnsAt.remove(resident);
        rooms.put(anchor.asLong(), resident);
        setDirty();
    }

    void died(String resident, long gameTime) {
        present.remove(resident);
        returnsAt.put(resident, gameTime + RETURN_DELAY);
        rooms.replaceAll((anchor, who) -> who.equals(resident) ? "" : who);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag roomTag = new CompoundTag();
        rooms.forEach((anchor, who) -> roomTag.putString(Long.toString(anchor), who));
        tag.put("Rooms", roomTag);
        CompoundTag presentTag = new CompoundTag();
        present.forEach((who, uuid) -> presentTag.putUUID(who, uuid));
        tag.put("Present", presentTag);
        CompoundTag awayTag = new CompoundTag();
        returnsAt.forEach(awayTag::putLong);
        tag.put("ReturnsAt", awayTag);
        ListTag flagTag = new ListTag();
        flags.forEach(f -> flagTag.add(StringTag.valueOf(f)));
        tag.put("Flags", flagTag);
        tag.putLong("LastDay", lastDay);
        tag.putLong("LastArrivalDay", lastArrivalDay);
        tag.putBoolean("FoundryBuilt", foundryBuilt);
        tag.putLong("KeeperPos", keeperPos);
        tag.putLong("DescentPos", descentPos);
        tag.putLong("NetherLanding", netherLanding);
        tag.putLongArray("Seals", seals.stream().mapToLong(Long::longValue).toArray());
        tag.putInt("FoundryTop", foundryTop);
        tag.putInt("FoundryBottom", foundryBottom);
        return tag;
    }

    private static TownData load(CompoundTag tag, HolderLookup.Provider registries) {
        TownData data = new TownData();
        CompoundTag roomTag = tag.getCompound("Rooms");
        for (String key : roomTag.getAllKeys()) {
            data.rooms.put(Long.parseLong(key), roomTag.getString(key));
        }
        CompoundTag presentTag = tag.getCompound("Present");
        for (String key : presentTag.getAllKeys()) {
            data.present.put(key, presentTag.getUUID(key));
        }
        CompoundTag awayTag = tag.getCompound("ReturnsAt");
        for (String key : awayTag.getAllKeys()) {
            data.returnsAt.put(key, awayTag.getLong(key));
        }
        ListTag flagTag = tag.getList("Flags", Tag.TAG_STRING);
        for (int i = 0; i < flagTag.size(); i++) {
            data.flags.add(flagTag.getString(i));
        }
        data.lastDay = tag.getLong("LastDay");
        data.lastArrivalDay = tag.getLong("LastArrivalDay");
        data.foundryBuilt = tag.getBoolean("FoundryBuilt");
        data.keeperPos = tag.getLong("KeeperPos");
        data.descentPos = tag.getLong("DescentPos");
        data.netherLanding = tag.getLong("NetherLanding");
        for (long seal : tag.getLongArray("Seals")) {
            data.seals.add(seal);
        }
        data.foundryTop = tag.getInt("FoundryTop");
        data.foundryBottom = tag.getInt("FoundryBottom");
        return data;
    }
}
