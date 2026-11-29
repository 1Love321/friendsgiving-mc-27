package com.cybersicilian.exile_tinkers.act0.client;

import com.cybersicilian.exile.rules.knapping.CarveGrid;
import com.cybersicilian.exile.rules.knapping.PixelMask;
import com.cybersicilian.exile_tinkers.act0.carving.CarvingBlock;
import com.cybersicilian.exile_tinkers.act0.carving.CarvingBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws a carving at the pixel: each cell of stock left is a sixteenth-of-a-block column of the stock's own texture,
 * that very pixel of it, so the piece on the ground is the part's sprite being cut out. Pixels splintered by a tear are
 * darker; the part's outline is chalked round its pixels until it is done.
 */
public class CarvingRenderer implements BlockEntityRenderer<CarvingBlockEntity> {
    private static final float CELL = 1.0F / PixelMask.SIZE;
    private static final float H = 1.5F / 16.0F;
    private static final int R = 240;
    private static final int G = 228;
    private static final int B = 200;

    public CarvingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CarvingBlockEntity carving, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Direction facing = carving.getBlockState().getValue(CarvingBlock.FACING);
        CarveGrid.Work work = carving.work();
        TextureAtlasSprite sprite = sprite(carving.display().defaultBlockState());
        VertexConsumer solid = buffers.getBuffer(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose last = pose.last();
        PixelMask stock = work.stock();
        for (int y = 0; y < PixelMask.SIZE; y++) {
            for (int x = 0; x < PixelMask.SIZE; x++) {
                if (!stock.has(x, y)) {
                    continue;
                }
                int[] c = CarvingBlock.toBlock(facing, x, y);
                int shade = work.rough().has(x, y) ? 150 : 255;
                float u0 = sprite.getU(x * CELL);
                float u1 = sprite.getU((x + 1) * CELL);
                float v0 = sprite.getV(y * CELL);
                float v1 = sprite.getV((y + 1) * CELL);
                float x0 = c[0] * CELL;
                float z0 = c[1] * CELL;
                float x1 = x0 + CELL;
                float z1 = z0 + CELL;
                quad(solid, last, light, overlay, shade, u0, v0, u1, v1, 0, 1, 0,
                        x0, H, z0, x0, H, z1, x1, H, z1, x1, H, z0);
                int side = shade * 3 / 4;
                if (!in(facing, stock, c[0], c[1] - 1)) {
                    quad(solid, last, light, overlay, side, u0, v0, u1, v1, 0, 0, -1,
                            x1, H, z0, x1, 0, z0, x0, 0, z0, x0, H, z0);
                }
                if (!in(facing, stock, c[0], c[1] + 1)) {
                    quad(solid, last, light, overlay, side, u0, v0, u1, v1, 0, 0, 1,
                            x0, H, z1, x0, 0, z1, x1, 0, z1, x1, H, z1);
                }
                if (!in(facing, stock, c[0] - 1, c[1])) {
                    quad(solid, last, light, overlay, side, u0, v0, u1, v1, -1, 0, 0,
                            x0, H, z0, x0, 0, z0, x0, 0, z1, x0, H, z1);
                }
                if (!in(facing, stock, c[0] + 1, c[1])) {
                    quad(solid, last, light, overlay, side, u0, v0, u1, v1, 1, 0, 0,
                            x1, H, z1, x1, 0, z1, x1, 0, z0, x1, H, z0);
                }
            }
        }
        if (!work.done()) {
            outline(facing, work.piece(), pose, buffers.getBuffer(RenderType.lines()));
        }
    }

    /** The stock's side texture: wood's grain, bone's. */
    private static TextureAtlasSprite sprite(BlockState state) {
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        List<BakedQuad> quads = model.getQuads(state, Direction.NORTH, RandomSource.create(42));
        return quads.isEmpty() ? model.getParticleIcon() : quads.getFirst().getSprite();
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, int light, int overlay, int shade,
                             float u0, float v0, float u1, float v1, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        out.addVertex(pose, ax, ay, az).setColor(shade, shade, shade, 255).setUv(u0, v0).setOverlay(overlay)
                .setLight(light).setNormal(pose, nx, ny, nz);
        out.addVertex(pose, bx, by, bz).setColor(shade, shade, shade, 255).setUv(u0, v1).setOverlay(overlay)
                .setLight(light).setNormal(pose, nx, ny, nz);
        out.addVertex(pose, cx, cy, cz).setColor(shade, shade, shade, 255).setUv(u1, v1).setOverlay(overlay)
                .setLight(light).setNormal(pose, nx, ny, nz);
        out.addVertex(pose, dx, dy, dz).setColor(shade, shade, shade, 255).setUv(u1, v0).setOverlay(overlay)
                .setLight(light).setNormal(pose, nx, ny, nz);
    }

    /** Chalk round the part's pixels: every edge between a pixel of it and one outside it. */
    private static void outline(Direction facing, PixelMask piece, PoseStack pose, VertexConsumer lines) {
        PoseStack.Pose last = pose.last();
        float h = H + 0.004F;
        for (int bz = 0; bz < PixelMask.SIZE; bz++) {
            for (int bx = 0; bx < PixelMask.SIZE; bx++) {
                if (!in(facing, piece, bx, bz)) {
                    continue;
                }
                float x0 = bx * CELL;
                float z0 = bz * CELL;
                float x1 = x0 + CELL;
                float z1 = z0 + CELL;
                if (!in(facing, piece, bx, bz - 1)) {
                    line(lines, last, x0, h, z0, x1, h, z0);
                }
                if (!in(facing, piece, bx, bz + 1)) {
                    line(lines, last, x0, h, z1, x1, h, z1);
                }
                if (!in(facing, piece, bx - 1, bz)) {
                    line(lines, last, x0, h, z0, x0, h, z1);
                }
                if (!in(facing, piece, bx + 1, bz)) {
                    line(lines, last, x1, h, z0, x1, h, z1);
                }
            }
        }
    }

    private static boolean in(Direction facing, PixelMask m, int bx, int bz) {
        if (bx < 0 || bz < 0 || bx >= PixelMask.SIZE || bz >= PixelMask.SIZE) {
            return false;
        }
        int[] p = CarvingBlock.toSprite(facing, bx, bz);
        return m.has(p[0], p[1]);
    }

    private static void line(VertexConsumer lines, PoseStack.Pose pose, float ax, float ay, float az,
                             float bx, float by, float bz) {
        float nx = bx - ax;
        float nz = bz - az;
        float len = (float) Math.sqrt(nx * nx + nz * nz);
        lines.addVertex(pose, ax, ay, az).setColor(R, G, B, 200).setNormal(pose, nx / len, 0.0F, nz / len);
        lines.addVertex(pose, bx, by, bz).setColor(R, G, B, 200).setNormal(pose, nx / len, 0.0F, nz / len);
    }
}
