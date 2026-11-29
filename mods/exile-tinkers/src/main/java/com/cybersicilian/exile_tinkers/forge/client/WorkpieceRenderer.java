package com.cybersicilian.exile_tinkers.forge.client;

import com.cybersicilian.exile_tinkers.forge.Heat;
import com.cybersicilian.exile_tinkers.forge.WorkpieceBlock;
import com.cybersicilian.exile_tinkers.forge.WorkpieceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the metal on the anvil: the ingots lying flat across the face, along the smith's left-right axis, one beside
 * the next when more were added. Hot metal is drawn full bright, so it glows on a dark anvil.
 *
 * <p>TODO(#268-style art pass): a glow tint by heat, a target mark and the zone lines on the face.
 */
public class WorkpieceRenderer implements BlockEntityRenderer<WorkpieceBlockEntity> {
    public WorkpieceRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WorkpieceBlockEntity entity, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        ItemStack piece = entity.piece();
        if (piece.isEmpty() || entity.getLevel() == null) {
            return;
        }
        boolean hot = Heat.of(piece, entity.getLevel().getGameTime()) >= WorkpieceBlock.GLOW_AT;
        int shown = Math.min(piece.getCount(), 4);
        Direction right = entity.getBlockState().getValue(WorkpieceBlock.FACING);
        ItemStack one = piece.copyWithCount(1);
        pose.pushPose();
        pose.translate(0.5, 0.04, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-right.toYRot()));
        for (int i = 0; i < shown; i++) {
            pose.pushPose();
            pose.translate(0.0, i * 0.03, (i - (shown - 1) / 2.0) * 0.12);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(0.55F, 0.55F, 0.55F);
            Minecraft.getInstance().getItemRenderer().renderStatic(one, ItemDisplayContext.FIXED,
                    hot ? LightTexture.FULL_BRIGHT : light, overlay, pose, buffers, entity.getLevel(), 0);
            pose.popPose();
        }
        pose.popPose();
    }
}
