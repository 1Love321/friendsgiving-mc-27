package com.cybersicilian.exile_core.storage.client;

import com.cybersicilian.exile_core.storage.StakeMatch;
import com.cybersicilian.exile_core.storage.StockpilePayloads;
import com.cybersicilian.exile_core.storage.StockpileStakeBlockEntity;
import com.cybersicilian.exile_core.storage.StorageRegistry;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side of the live stockpile: the stake view, and the preview cordon. While you hold a stake, each tick finds
 * the lone stake the one in your hand would pair with if you set it where you are aiming (the same rule the server
 * uses: nearest valid first, ties to the smaller position key); that stake's renderer draws a dashed cordon to it.
 */
public final class StockpileClient {
    @Nullable private static BlockPos previewFrom, previewTo;

    private StockpileClient() {}

    static void init() { NeoForge.EVENT_BUS.addListener(StockpileClient::tick); }

    /** Where the stake at {@code stake} would pair to, for the preview; null when it is not the one. */
    @Nullable
    static BlockPos previewFor(BlockPos stake) { return stake.equals(previewFrom) ? previewTo : null; }

    public static void openView(StockpilePayloads.View msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof StockpileScreen open && open.pos().equals(msg.pos())) open.refresh(msg);
        else mc.setScreen(new StockpileScreen(msg));
    }

    private static void tick(ClientTickEvent.Post e) {
        previewFrom = previewTo = null;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null) return;
        if (!player.getMainHandItem().is(StorageRegistry.STAKE_ITEM.get()) && !player.getOffhandItem().is(StorageRegistry.STAKE_ITEM.get())) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos target = level.getBlockState(hit.getBlockPos()).canBeReplaced() ? hit.getBlockPos() : hit.getBlockPos().relative(hit.getDirection());
        int side = StakeMatch.clientMaxSide;
        for (StockpileStakeBlockEntity s : StakeMatch.lone(level, target, side + 1, 0)) {
            if (!StakeMatch.fits(s.getBlockPos(), target, side) || crossesAnother(level, s.getBlockPos(), target, side)) continue;
            previewFrom = s.getBlockPos();
            previewTo = target.immutable();
            return;
        }
    }

    /** Whether the ground between two stakes overlaps a stockpile the client knows of (its owning stakes nearby). */
    private static boolean crossesAnother(Level level, BlockPos a, BlockPos b, int side) {
        AABB ground = new AABB(Math.min(a.getX(), b.getX()) + 1, a.getY(), Math.min(a.getZ(), b.getZ()) + 1,
                Math.max(a.getX(), b.getX()), a.getY() + StakeMatch.clientMaxHeight, Math.max(a.getZ(), b.getZ()));
        boolean[] hit = {false};
        StakeMatch.forEachStake(level, a, side + 16, s -> {
            AABB v = s.volume();
            if (v != null && v.intersects(ground)) hit[0] = true;
        });
        return hit[0];
    }
}
