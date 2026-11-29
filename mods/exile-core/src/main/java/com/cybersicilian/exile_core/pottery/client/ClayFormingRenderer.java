package com.cybersicilian.exile_core.pottery.client;

import com.cybersicilian.exile.rules.pottery.ClayForm;
import com.cybersicilian.exile.rules.pottery.ClayPattern;
import com.cybersicilian.exile_core.pottery.ClayFormingBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/**
 * The clay being formed: every laid voxel as a little block of clay (inner faces skipped), the working layer's
 * still-missing cells as a pale ghost, and clay the form doesn't want tinted red.
 */
public class ClayFormingRenderer implements BlockEntityRenderer<ClayFormingBlockEntity> {
    private static final float V = 1f / ClayPattern.SIZE;
    private static final int CLAY = 0xFFFFFFFF;
    private static final int WRONG = 0xFFE07060;
    private static final int GHOST = 0x60FFFFFF;

    @Override
    public void render(ClayFormingBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ClayForm form = be.form();
        ClayPattern pattern = be.pattern();
        TextureAtlasSprite clay = Boxes.sprite(Boxes.CLAY);
        PoseStack.Pose p = pose.last();
        int working = pattern == null ? -1 : form.workingLayer(pattern);

        VertexConsumer solid = buffers.getBuffer(RenderType.cutout());
        for (int y = 0; y < ClayPattern.MAX_LAYERS; y++) {
            long layer = form.layer(y);
            if (layer == 0) continue;
            long wrong = pattern == null ? 0 : form.extra(pattern, y);
            for (int z = 0; z < ClayPattern.SIZE; z++) {
                for (int x = 0; x < ClayPattern.SIZE; x++) {
                    if ((layer & ClayPattern.bit(x, z)) == 0) continue;
                    int faces = 0;
                    for (Direction d : Direction.values()) {
                        if (!form.get(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ())) faces |= 1 << d.ordinal();
                    }
                    int colour = (wrong & ClayPattern.bit(x, z)) != 0 ? WRONG : CLAY;
                    Boxes.box(solid, p, clay, x * V, y * V, z * V, (x + 1) * V, (y + 1) * V, (z + 1) * V,
                            colour, light, OverlayTexture.NO_OVERLAY, faces);
                }
            }
        }

        if (working < 0) return;
        long ghost = form.missing(pattern, working);
        if (ghost == 0) return;
        VertexConsumer glass = buffers.getBuffer(RenderType.translucent());
        float inset = 0.15f * V;
        for (int z = 0; z < ClayPattern.SIZE; z++) {
            for (int x = 0; x < ClayPattern.SIZE; x++) {
                if ((ghost & ClayPattern.bit(x, z)) == 0) continue;
                Boxes.box(glass, p, clay, x * V + inset, working * V, z * V + inset, (x + 1) * V - inset,
                        (working + 1) * V - inset, (z + 1) * V - inset, GHOST, light, OverlayTexture.NO_OVERLAY, Boxes.ALL);
            }
        }
    }
}
