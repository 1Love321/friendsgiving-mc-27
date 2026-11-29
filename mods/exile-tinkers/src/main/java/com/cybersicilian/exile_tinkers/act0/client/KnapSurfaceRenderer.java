package com.cybersicilian.exile_tinkers.act0.client;

import com.cybersicilian.exile.rules.knapping.KnapGrid;
import com.cybersicilian.exile_tinkers.act0.knapping.KnapSurfaceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws a knapping surface: a thin bed of the stone, the chips still on it as little blocks of that stone, and,
 * once a head is chosen, its outline as a pale line around the chips the head keeps (the ghost of the finished piece).
 */
public class KnapSurfaceRenderer implements BlockEntityRenderer<KnapSurfaceBlockEntity> {
    private static final float CELL = 1.0F / KnapGrid.SIZE;
    /** The bed under the chips and the chips' own height. */
    private static final float BED = 0.5F / 16.0F;
    private static final float CHIP = 1.5F / 16.0F;
    /** Outline colour: Act 0's warm off-white, half see-through. */
    private static final int R = 240;
    private static final int G = 228;
    private static final int B = 200;
    private static final int A = 200;

    public KnapSurfaceRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(KnapSurfaceBlockEntity surface, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        BlockState look = surface.display().defaultBlockState();
        BlockRenderDispatcher blocks = Minecraft.getInstance().getBlockRenderer();
        long chips = surface.chips();

        // The bed, a little inset so the chips read against it.
        pose.pushPose();
        pose.translate(CELL * 0.25F, 0.0F, CELL * 0.25F);
        pose.scale(1.0F - CELL * 0.5F, BED, 1.0F - CELL * 0.5F);
        blocks.renderSingleBlock(look, pose, buffers, light, overlay);
        pose.popPose();

        for (int y = 0; y < KnapGrid.SIZE; y++) {
            for (int x = 0; x < KnapGrid.SIZE; x++) {
                if (!KnapGrid.has(chips, x, y)) {
                    continue;
                }
                pose.pushPose();
                pose.translate(x * CELL + CELL * 0.05F, BED, y * CELL + CELL * 0.05F);
                pose.scale(CELL * 0.9F, CHIP, CELL * 0.9F);
                blocks.renderSingleBlock(look, pose, buffers, light, overlay);
                pose.popPose();
            }
        }

        long mask = surface.patternMask();
        if (mask != 0) {
            outline(pose, buffers.getBuffer(RenderType.lines()), mask, BED + CHIP + 0.004F);
        }
    }

    /** Lines along every edge between a kept cell and a struck one (or the grid's border). */
    private static void outline(PoseStack pose, VertexConsumer lines, long mask, float h) {
        PoseStack.Pose last = pose.last();
        for (int y = 0; y < KnapGrid.SIZE; y++) {
            for (int x = 0; x < KnapGrid.SIZE; x++) {
                if (!KnapGrid.has(mask, x, y)) {
                    continue;
                }
                float x0 = x * CELL;
                float x1 = x0 + CELL;
                float z0 = y * CELL;
                float z1 = z0 + CELL;
                if (!KnapGrid.has(mask, x, y - 1)) {
                    line(lines, last, x0, h, z0, x1, h, z0);
                }
                if (!KnapGrid.has(mask, x, y + 1)) {
                    line(lines, last, x0, h, z1, x1, h, z1);
                }
                if (!KnapGrid.has(mask, x - 1, y)) {
                    line(lines, last, x0, h, z0, x0, h, z1);
                }
                if (!KnapGrid.has(mask, x + 1, y)) {
                    line(lines, last, x1, h, z0, x1, h, z1);
                }
            }
        }
    }

    private static void line(VertexConsumer lines, PoseStack.Pose pose, float ax, float ay, float az,
                             float bx, float by, float bz) {
        float nx = bx - ax;
        float nz = bz - az;
        float len = (float) Math.sqrt(nx * nx + nz * nz);
        nx /= len;
        nz /= len;
        lines.addVertex(pose, ax, ay, az).setColor(R, G, B, A).setNormal(pose, nx, 0.0F, nz);
        lines.addVertex(pose, bx, by, bz).setColor(R, G, B, A).setNormal(pose, nx, 0.0F, nz);
    }
}
