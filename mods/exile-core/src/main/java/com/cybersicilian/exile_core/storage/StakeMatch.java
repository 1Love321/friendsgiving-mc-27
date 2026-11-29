package com.cybersicilian.exile_core.storage;

import com.cybersicilian.exile.rules.Stockpiles;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Finding stakes for a new one to pair with (Ian, 29 Nov 2026: stakes auto-match any unpaired stake, not only your
 * last one). A lone stake is any stake block entity with no partner, whoever drove it and whenever, including one
 * left behind when its partner broke. Found by scanning the loaded block entities near the new stake, so nothing
 * extra is saved and restarts lose nothing. Shared by the server (pairing) and the client (the preview cordon).
 */
public final class StakeMatch {
    /** The local player's allowance, as last sent by the server ({@link StockpilePayloads.Reach}); client only. */
    public static volatile int clientMaxSide = Stockpiles.DEFAULT_SIZES.get(0).maxSide();
    public static volatile int clientMaxHeight = Stockpiles.DEFAULT_SIZES.get(0).maxHeight();

    private StakeMatch() {}

    /** Every loaded stake within {@code r} blocks (x and z) of {@code center}. */
    public static void forEachStake(Level level, BlockPos center, int r, Consumer<StockpileStakeBlockEntity> out) {
        int x0 = (center.getX() - r) >> 4, x1 = (center.getX() + r) >> 4;
        int z0 = (center.getZ() - r) >> 4, z1 = (center.getZ() + r) >> 4;
        for (int cx = x0; cx <= x1; cx++) {
            for (int cz = z0; cz <= z1; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!(be instanceof StockpileStakeBlockEntity stake) || stake.isRemoved()) continue;
                    BlockPos p = stake.getBlockPos();
                    if (Math.abs(p.getX() - center.getX()) <= r && Math.abs(p.getZ() - center.getZ()) <= r) out.accept(stake);
                }
            }
        }
    }

    /**
     * Unpaired stakes other than {@code target} within {@code r} blocks across and {@code dy} up or down, nearest
     * first; ties go to the smaller position key, so the choice never depends on chunk or map order.
     */
    public static List<StockpileStakeBlockEntity> lone(Level level, BlockPos target, int r, int dy) {
        List<StockpileStakeBlockEntity> out = new ArrayList<>();
        forEachStake(level, target, r, s -> {
            BlockPos p = s.getBlockPos();
            if (s.partner() == null && !p.equals(target) && Math.abs(p.getY() - target.getY()) <= dy) out.add(s);
        });
        out.sort(Comparator.<StockpileStakeBlockEntity>comparingDouble(s -> s.getBlockPos().distSqr(target))
                .thenComparingLong(s -> s.getBlockPos().asLong()));
        return out;
    }

    /** Whether stakes at these two cells mark a stockpile within {@code maxSide}: same level, diagonal corners outside ground at most {@code maxSide} across. */
    public static boolean fits(BlockPos a, BlockPos b, int maxSide) {
        return Stockpiles.fitsOutside(StockpileData.pos(a), StockpileData.pos(b), new Stockpiles.Size(0, Math.max(1, maxSide), 1));
    }
}
