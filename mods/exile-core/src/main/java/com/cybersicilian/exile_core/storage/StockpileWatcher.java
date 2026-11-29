package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Stockpiles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Keeps each stockpile's size and tally live (Ian, 29 Nov 2026: "whenever it receives a block update it should
 * update dimensions"). Any block update in a stockpile's footprint, from its floor to just above its cap, queues the
 * stockpile; at the end of the level's tick each queued stockpile is re-measured once, however many blocks changed.
 *
 * <p>The rule (exile-rules {@link Stockpiles#liveHeight}): the footprint is fixed by the stakes; the height is the
 * clear space from the floor up to the lowest ceiling over the footprint, never above the cap set when it was
 * marked. A block standing on the floor or on a stored block is stored; one with air under it is a ceiling. Blocks
 * left above a lowered stockpile stay in the world and stop counting, and players nearby are told once.
 *
 * <p>Also sends each player their stake reach ({@link StockpilePayloads.Reach}) when it changes.
 */
public final class StockpileWatcher {
    private static final Map<ResourceKey<Level>, Set<Long>> PENDING = new HashMap<>();
    private static final Map<UUID, Long> SENT_REACH = new HashMap<>();
    private static final int TELL_RADIUS = 16, REACH_EVERY_TICKS = 40;

    /** Queues a re-measure of the stockpile this stake marks (any stake of the pair, or any key the tick resolves). */
    public static void schedule(ServerLevel level, BlockPos stake) {
        PENDING.computeIfAbsent(level.dimension(), k -> new LinkedHashSet<>()).add(stake.asLong());
    }

    @SubscribeEvent
    public void onNeighborNotify(BlockEvent.NeighborNotifyEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        StockpileData data = StockpileData.get(sl);
        List<Stockpiles.Area> areas = data.view();
        if (areas.isEmpty()) return;
        BlockPos p = e.getPos();
        int x = p.getX(), y = p.getY(), z = p.getZ();
        for (Stockpiles.Area a : areas) {
            if (x < a.minX() || x > a.maxX() || z < a.minZ() || z > a.maxZ() || y < a.y()) continue;
            if (y > a.y() + Math.max(data.cap(a), a.height())) continue;
            schedule(sl, StockpileData.block(a.stakeA()));
        }
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        Set<Long> keys = PENDING.remove(sl.dimension());
        if (keys == null || keys.isEmpty()) return;
        StockpileData data = StockpileData.get(sl);
        Set<Stockpiles.Area> done = new HashSet<>();
        for (long k : keys) {
            Stockpiles.Area a = data.byStake(BlockPos.of(k));
            if (a != null && done.add(a)) recompute(sl, a);
        }
    }

    /**
     * Re-measures one stockpile now: its live height, then its tally on both stakes. Returns the stockpile as it
     * stands afterwards (the same one if nothing changed, or if part of it is not loaded).
     */
    public static Stockpiles.Area recompute(ServerLevel level, Stockpiles.Area area) {
        StockpileData data = StockpileData.get(level);
        int cap = Math.max(1, data.cap(area));
        int w = area.maxX() - area.minX() + 1, d = area.maxZ() - area.minZ() + 1;
        boolean[][] columns = new boolean[w * d][cap];
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int i = 0; i < w * d; i++) {
            int x = area.minX() + i % w, z = area.minZ() + i / w;
            for (int dy = 0; dy < cap; dy++) {
                m.set(x, area.y() + dy, z);
                if (!level.isLoaded(m)) return area;   // half-loaded: measure once it is all here
                columns[i][dy] = StockpileService.occupied(level.getBlockState(m));
            }
        }
        int h = Stockpiles.liveHeight(cap, columns);
        Stockpiles.Area now = area;
        if (h != area.height()) {
            now = Stockpiles.Area.between(area.stakeA(), area.stakeB(), h);
            if (!data.replace(area, now)) return area;
            if (h < area.height()) {
                int left = Stockpiles.orphaned(columns, area.height(), h);
                if (left > 0) tell(level, now, Component.translatable("exile_core.stockpile.shrunk", h, left));
            }
        }

        Map<ResourceLocation, Long> counts = StockpileService.INSTANCE.stockpileContents(level, now);
        int used = 0;
        List<StockpileStakeBlockEntity.TallyLine> lines = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Long> c : counts.entrySet()) {
            used += (int) (long) c.getValue();
            Item item = BuiltInRegistries.ITEM.get(c.getKey());
            lines.add(new StockpileStakeBlockEntity.TallyLine(item, (int) (long) c.getValue()));
        }
        lines.sort((a, b) -> a.count() != b.count() ? Integer.compare(b.count(), a.count())
                : BuiltInRegistries.ITEM.getKey(a.item()).compareTo(BuiltInRegistries.ITEM.getKey(b.item())));
        for (BlockPos stake : List.of(StockpileData.block(now.stakeA()), StockpileData.block(now.stakeB()))) {
            if (level.isLoaded(stake) && level.getBlockEntity(stake) instanceof StockpileStakeBlockEntity be) {
                be.sync(h, used, now.capacity(), counts.size(), lines);
            }
        }
        return now;
    }

    private static void tell(ServerLevel level, Stockpiles.Area a, Component msg) {
        double cx = (a.minX() + a.maxX() + 1) / 2.0, cz = (a.minZ() + a.maxZ() + 1) / 2.0;
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(cx, a.y(), cz) <= TELL_RADIUS * TELL_RADIUS) p.displayClientMessage(msg, true);
        }
    }

    // --- stake reach for the preview ---------------------------------------------------------------------------

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        SENT_REACH.remove(e.getEntity().getUUID());
        if (e.getEntity() instanceof ServerPlayer sp) sendReach(sp);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { SENT_REACH.remove(e.getEntity().getUUID()); }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer sp && sp.tickCount % REACH_EVERY_TICKS == 0) sendReach(sp);
    }

    private static void sendReach(ServerPlayer sp) {
        if (sp instanceof FakePlayer) return;
        Stockpiles.Size size = StockpileStakes.sizeFor(sp);
        long packed = ((long) size.maxSide() << 32) | size.maxHeight();
        Long last = SENT_REACH.put(sp.getUUID(), packed);
        if (last == null || last != packed) PacketDistributor.sendToPlayer(sp, new StockpilePayloads.Reach(size.maxSide(), size.maxHeight()));
    }
}
