package com.cybersicilian.exile_frontier.foundry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** The Wake Hall's cryopods: where each one is, whether its glass still stands, and who has already woken. */
public final class CryoData extends SavedData {
    private static final String NAME = "exile_frontier_cryo";

    /** A pod: the block its sleeper stands in, and the way they face to step out. */
    public static final class Pod {
        final BlockPos at;
        final Direction out;
        boolean sealed = true;

        Pod(BlockPos at, Direction out) {
            this.at = at;
            this.out = out;
        }
    }

    private final List<Pod> pods = new ArrayList<>();
    private final Set<UUID> woken = new HashSet<>();

    public static CryoData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(CryoData::new, CryoData::load, null), NAME);
    }

    void recordPods(List<Pod> built) {
        pods.clear();
        pods.addAll(built);
        setDirty();
    }

    List<Pod> pods() {
        return pods;
    }

    boolean hasWoken(UUID player) {
        return woken.contains(player);
    }

    void markWoken(UUID player) {
        woken.add(player);
        setDirty();
    }

    /** The first pod still sealed, else any pod (late arrivals share), or null before the Foundry is built. */
    Pod nextPod(UUID player) {
        for (Pod pod : pods) {
            if (pod.sealed) {
                return pod;
            }
        }
        return pods.isEmpty() ? null : pods.get(Math.floorMod(player.hashCode(), pods.size()));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Pod pod : pods) {
            CompoundTag p = new CompoundTag();
            p.putLong("At", pod.at.asLong());
            p.putInt("Out", pod.out.get2DDataValue());
            p.putBoolean("Sealed", pod.sealed);
            list.add(p);
        }
        tag.put("Pods", list);
        ListTag ids = new ListTag();
        woken.forEach(id -> ids.add(NbtUtils.createUUID(id)));
        tag.put("Woken", ids);
        return tag;
    }

    private static CryoData load(CompoundTag tag, HolderLookup.Provider registries) {
        CryoData data = new CryoData();
        for (Tag t : tag.getList("Pods", Tag.TAG_COMPOUND)) {
            CompoundTag p = (CompoundTag) t;
            Pod pod = new Pod(BlockPos.of(p.getLong("At")), Direction.from2DDataValue(p.getInt("Out")));
            pod.sealed = p.getBoolean("Sealed");
            data.pods.add(pod);
        }
        for (Tag t : tag.getList("Woken", Tag.TAG_INT_ARRAY)) {
            data.woken.add(NbtUtils.loadUUID(t));
        }
        return data;
    }
}
