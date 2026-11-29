package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Pos;
import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.Stockpiles;
import com.cybersicilian.exile_core.data.ExileXp;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Marking stockpiles with stakes, which stand outside the stockpile at diagonal corners of its cordon (Ian, 29 Nov
 * 2026). A new stake pairs with the nearest lone stake it can (see {@link StakeMatch}): one
 * on the same level, at the opposite corner of ground at most the size the placer's Construction allows, whose ground touches
 * no other stockpile. Nearest first, ties to the smaller position key. With none it waits, as a lone stake, for one.
 * Lone stakes are just stakes with no partner, so they survive restarts with nothing extra saved.
 */
public final class StockpileStakes {
    /** How far a stake looks for a lone one to explain why it did not pair. */
    private static final int EXPLAIN_RADIUS = 16, EXPLAIN_DY = 3;
    /** How close you must stand to a stake to lift blocks off its stockpile through the view. */
    private static final double TAKE_REACH_SQR = 8 * 8;

    private StockpileStakes() {}

    public static Stockpiles.Size sizeFor(ServerPlayer player) {
        return StockpileSizeTable.INSTANCE.sizeFor(ExileXp.of(player).level(Skill.CONSTRUCTION));
    }

    private static Stockpiles.Area areaBetween(BlockPos a, BlockPos b, int height) {
        return Stockpiles.Area.inside(StockpileData.pos(a), StockpileData.pos(b), height);
    }

    private static boolean crossesAnother(StockpileData data, Stockpiles.Area area) {
        return !data.touching(StockpileData.block(new Pos(area.minX(), area.y(), area.minZ())),
                StockpileData.block(new Pos(area.maxX(), area.topY(), area.maxZ()))).isEmpty();
    }

    static void placed(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        StockpileData data = StockpileData.get(level);
        Stockpiles.Size size = sizeFor(player);
        if (!(level.getBlockEntity(pos) instanceof StockpileStakeBlockEntity self) || self.partner() != null) return;

        for (StockpileStakeBlockEntity other : StakeMatch.lone(level, pos, size.maxSide() + 1, 0)) {
            BlockPos o = other.getBlockPos();
            if (!StakeMatch.fits(o, pos, size.maxSide())) continue;
            Stockpiles.Area area = areaBetween(o, pos, size.maxHeight());
            if (crossesAnother(data, area)) continue;
            mark(player, level, data, area, size.maxHeight(), other, self);
            return;
        }

        // Nothing to pair with: say why, from the nearest lone stake around, or just that this one waits.
        List<StockpileStakeBlockEntity> around = StakeMatch.lone(level, pos, EXPLAIN_RADIUS, EXPLAIN_DY);
        if (around.isEmpty()) {
            say(player, Component.translatable("exile_core.stockpile.first_stake", size.maxSide(), size.maxSide()));
            return;
        }
        BlockPos near = around.get(0).getBlockPos();
        if (near.getY() != pos.getY()) say(player, Component.translatable("exile_core.stockpile.not_level"));
        else if (Math.abs(near.getX() - pos.getX()) < 2 || Math.abs(near.getZ() - pos.getZ()) < 2)
            say(player, Component.translatable("exile_core.stockpile.too_close"));
        else if (!StakeMatch.fits(near, pos, size.maxSide())) say(player, Component.translatable("exile_core.stockpile.too_big", size.maxSide(), size.maxSide()));
        else say(player, Component.translatable("exile_core.stockpile.overlaps"));
    }

    private static void mark(ServerPlayer player, ServerLevel level, StockpileData data, Stockpiles.Area area, int cap,
                             StockpileStakeBlockEntity other, StockpileStakeBlockEntity self) {
        data.add(area, cap);
        other.pair(self.getBlockPos(), area.height(), area.stakesOutside());
        self.pair(other.getBlockPos(), area.height(), area.stakesOutside());
        Stockpiles.Area live = StockpileWatcher.recompute(level, area);
        level.playSound(null, self.getBlockPos(), SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1f, 1f);
        say(player, Component.translatable("exile_core.stockpile.marked",
                live.maxX() - live.minX() + 1, live.maxZ() - live.minZ() + 1, live.height()));
    }

    static void removed(ServerLevel level, BlockPos pos) {
        Stockpiles.Area area = StockpileData.get(level).removeByStake(pos);
        if (area == null) return;
        BlockPos a = StockpileData.block(area.stakeA()), b = StockpileData.block(area.stakeB());
        BlockPos other = a.equals(pos) ? b : a;
        if (level.getBlockEntity(other) instanceof StockpileStakeBlockEntity be) be.pair(null, 0, false);
    }

    /** Using a stake with an empty hand: a lone stake says what it waits for; a paired one opens the stockpile's view. */
    static void use(ServerPlayer player, ServerLevel level, BlockPos pos) {
        Stockpiles.Area area = StockpileData.get(level).byStake(pos);
        if (area == null) {
            Stockpiles.Size size = sizeFor(player);
            say(player, Component.translatable("exile_core.stockpile.unpaired", size.maxSide(), size.maxSide(), size.maxHeight()));
            return;
        }
        sendView(player, level, pos, area);
    }

    private static void sendView(ServerPlayer player, ServerLevel level, BlockPos stake, Stockpiles.Area area) {
        List<StockpilePayloads.Entry> entries = StockpileService.INSTANCE.view(level, area);
        int used = 0;
        for (StockpilePayloads.Entry e : entries) used += e.count();
        PacketDistributor.sendToPlayer(player, new StockpilePayloads.View(stake, used, area.capacity(), area.height(),
                StockpileData.get(level).cap(area), entries));
    }

    /** The view's take: lift one block (or a stack) of that kind off the top of the pile into the player's hands. */
    static void take(ServerPlayer player, StockpilePayloads.Take msg) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = msg.pos();
        if (player.isSpectator() || !level.isLoaded(pos) || player.distanceToSqr(pos.getCenter()) > TAKE_REACH_SQR) return;
        Stockpiles.Area area = StockpileData.get(level).byStake(pos);
        if (area == null) return;
        Item item = BuiltInRegistries.ITEM.get(msg.item());
        if (item == Items.AIR) return;
        ItemStack got = StockpileService.INSTANCE.takeFromTop(level, area, item, msg.stack() ? item.getDefaultMaxStackSize() : 1);
        if (got.isEmpty()) {
            say(player, Component.translatable("exile_core.stockpile.buried", new ItemStack(item).getHoverName()));
        } else {
            if (!player.getInventory().add(got) && !got.isEmpty()) player.drop(got, false);
            InventoryLock.evict(player);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3f, 1f);
        }
        Stockpiles.Area live = StockpileWatcher.recompute(level, area);
        sendView(player, level, pos, live);
    }

    private static void say(ServerPlayer player, Component msg) { player.displayClientMessage(msg, true); }
}
