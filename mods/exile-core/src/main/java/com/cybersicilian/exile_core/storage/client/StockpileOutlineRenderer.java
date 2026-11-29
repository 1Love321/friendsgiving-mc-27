package com.cybersicilian.exile_core.storage.client;

import com.cybersicilian.exile_core.storage.StockpileStakeBlockEntity;
import com.cybersicilian.exile_core.storage.StorageRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The light outline of a stockpile: a twine-coloured box around its volume, drawn by one stake of the pair while
 * the player holds stakes or looks at the stockpile or a stake of it.
 */
public final class StockpileOutlineRenderer implements BlockEntityRenderer<StockpileStakeBlockEntity> {
    @Override
    public void render(StockpileStakeBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (!be.drawsOutline()) return;
        AABB volume = be.volume();
        if (volume == null || !visible(be, volume)) return;
        BlockPos p = be.getBlockPos();
        AABB local = volume.move(-p.getX(), -p.getY(), -p.getZ()).inflate(0.002);
        LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()), local, 0.86f, 0.74f, 0.47f, 0.9f);
    }

    private static boolean visible(StockpileStakeBlockEntity be, AABB volume) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return false;
        if (player.getMainHandItem().is(StorageRegistry.STAKE_ITEM.get()) || player.getOffhandItem().is(StorageRegistry.STAKE_ITEM.get())) return true;
        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult bh) || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockPos at = bh.getBlockPos();
        return volume.contains(Vec3.atCenterOf(at)) || at.equals(be.partner()) || at.equals(be.getBlockPos());
    }

    @Override
    public boolean shouldRenderOffScreen(StockpileStakeBlockEntity be) { return true; }

    @Override
    public AABB getRenderBoundingBox(StockpileStakeBlockEntity be) {
        AABB v = be.volume();
        return v != null ? v.inflate(1) : new AABB(be.getBlockPos());
    }
}
