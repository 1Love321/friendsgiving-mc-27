package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.Stockpiles;
import com.cybersicilian.exile_core.data.ExileXp;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Marking stockpiles with stakes. A player's first stake waits for a second; the second, if it sits at the same
 * height within the size their Construction level allows and the area touches no other stockpile, marks the area
 * between them. The waiting stake is remembered per player until the server stops.
 */
public final class StockpileStakes {
    private static final Map<UUID, GlobalPos> WAITING = new ConcurrentHashMap<>();

    private StockpileStakes() {}

    public static Stockpiles.Size sizeFor(ServerPlayer player) {
        return StockpileSizeTable.INSTANCE.sizeFor(ExileXp.of(player).level(Skill.CONSTRUCTION));
    }

    static void placed(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        StockpileData data = StockpileData.get(level);
        Stockpiles.Size size = sizeFor(player);
        GlobalPos first = WAITING.get(player.getUUID());
        WAITING.put(player.getUUID(), GlobalPos.of(level.dimension(), pos));

        if (first == null || !first.dimension().equals(level.dimension()) || first.pos().equals(pos)
                || !(level.getBlockEntity(first.pos()) instanceof StockpileStakeBlockEntity other) || other.partner() != null) {
            say(player, Component.translatable("exile_core.stockpile.first_stake", size.maxSide(), size.maxSide()));
            return;
        }
        Pos a = StockpileData.pos(first.pos()), b = StockpileData.pos(pos);
        if (a.y() != b.y()) {
            say(player, Component.translatable("exile_core.stockpile.not_level"));
            return;
        }
        if (!Stockpiles.fits(a, b, size)) {
            say(player, Component.translatable("exile_core.stockpile.too_big", size.maxSide(), size.maxSide()));
            return;
        }
        Stockpiles.Area area = Stockpiles.Area.between(a, b, size.maxHeight());
        if (!data.touching(StockpileData.block(new Pos(area.minX(), area.y(), area.minZ())),
                StockpileData.block(new Pos(area.maxX(), area.topY(), area.maxZ()))).isEmpty()) {
            say(player, Component.translatable("exile_core.stockpile.overlaps"));
            return;
        }
        data.add(area);
        other.pair(pos, area.height());
        if (level.getBlockEntity(pos) instanceof StockpileStakeBlockEntity self) self.pair(first.pos(), area.height());
        WAITING.remove(player.getUUID());
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1f, 1f);
        say(player, Component.translatable("exile_core.stockpile.marked",
                area.maxX() - area.minX() + 1, area.maxZ() - area.minZ() + 1, area.height()));
    }

    static void removed(ServerLevel level, BlockPos pos) {
        Stockpiles.Area area = StockpileData.get(level).removeByStake(pos);
        if (area == null) return;
        BlockPos a = StockpileData.block(area.stakeA()), b = StockpileData.block(area.stakeB());
        BlockPos other = a.equals(pos) ? b : a;
        if (level.getBlockEntity(other) instanceof StockpileStakeBlockEntity be) be.pair(null, 0);
    }

    /** The stake's tally (design bible: a tally board at each stockpile shows its counts; this is its first cut). */
    static void tally(ServerPlayer player, ServerLevel level, BlockPos pos) {
        Stockpiles.Area area = StockpileData.get(level).byStake(pos);
        if (area == null) {
            Stockpiles.Size size = sizeFor(player);
            say(player, Component.translatable("exile_core.stockpile.unpaired", size.maxSide(), size.maxSide(), size.maxHeight()));
            return;
        }
        int used = 0;
        Map<net.minecraft.resources.ResourceLocation, Long> counts = StockpileService.INSTANCE.stockpileContents(level, area);
        for (long n : counts.values()) used += (int) n;
        say(player, Component.translatable("exile_core.stockpile.tally", used, area.capacity(), counts.size()));
    }

    private static void say(ServerPlayer player, Component msg) { player.displayClientMessage(msg, true); }
}
