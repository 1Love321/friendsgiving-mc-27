package com.cybersicilian.exile_core.storage.client;

import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.storage.StakeMatch;
import com.cybersicilian.exile_core.storage.StockpileStakeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * A stake in the world. The stake that owns a stockpile strings the cordon: twine rope stake to stake around the
 * outside of the stockpile, at stake height and sagging between corners, with a peg at each corner that has no
 * stake. It also carries the tally slate, hung on its outward side: a chalk bar for how full the stockpile is, and a
 * chalk line per kind (most-stocked first) with a little picture of the block and tally marks, or a number past 20.
 * A lone stake draws a faint dashed cordon to where you are aiming a stake, when they would pair
 * ({@link StockpileClient#previewFor}). Everything is lit by the world, so it reads by day and by torchlight.
 *
 * <p>Note on buffers: a {@link MultiBufferSource} may end a batch when another render type is asked for, so each
 * group of geometry fetches its buffer right before drawing and never holds it across another type.
 */
public final class StakeRenderer implements BlockEntityRenderer<StockpileStakeBlockEntity> {
    static final ResourceLocation ROPE = ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "textures/entity/stockpile_rope.png");
    private static final ResourceLocation WOOD = ResourceLocation.withDefaultNamespace("textures/block/stripped_spruce_log.png");
    private static final ResourceLocation SLATE = ResourceLocation.withDefaultNamespace("textures/block/smooth_basalt.png");
    private static final ResourceLocation CHALK = ResourceLocation.withDefaultNamespace("textures/block/calcite.png");

    /** Rope height above the floor (the stake is 13/16 tall), its half-thickness, and the peg's half-width. */
    private static final float ROPE_Y = 0.72f, ROPE_W = 0.04f, PEG_W = 0.05f;
    /** Slate units: 1/120 of a block, about a sign's text pixel. */
    private static final float PX = 1 / 120f;
    private static final int CHALK_INK = 0xFFE6E2D6, PREVIEW_ALPHA = 120;

    private final Font font;
    private final ItemRenderer items;

    public StakeRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.getFont();
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(StockpileStakeBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        BlockPos p = be.getBlockPos();
        BlockPos partner = be.partner();
        if (partner != null) {
            if (!be.drawsOutline()) return;
            cordon(pose, buffers, level, p, partner, false);
            slate(be, pose, buffers, light);
        } else {
            BlockPos to = StockpileClient.previewFor(p);
            if (to != null) cordon(pose, buffers, level, p, to, true);
        }
    }

    // --- the cordon -------------------------------------------------------------------------------------------

    /** Rope around the rectangle with stakes at {@code a} and {@code b} as diagonal corners, in {@code origin}'s space. */
    private static void cordon(PoseStack pose, MultiBufferSource buffers, Level level, BlockPos a, BlockPos b, boolean preview) {
        BlockPos o = a;
        float x0 = Math.min(a.getX(), b.getX()) - o.getX() + 0.5f, x1 = Math.max(a.getX(), b.getX()) - o.getX() + 0.5f;
        float z0 = Math.min(a.getZ(), b.getZ()) - o.getZ() + 0.5f, z1 = Math.max(a.getZ(), b.getZ()) - o.getZ() + 0.5f;
        float[][] corners = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
        PoseStack.Pose last = pose.last();
        int alpha = preview ? PREVIEW_ALPHA : 255;
        VertexConsumer rope = buffers.getBuffer(preview ? RenderType.entityTranslucent(ROPE) : RenderType.entityCutoutNoCull(ROPE));
        for (int i = 0; i < 4; i++) {
            float[] c = corners[i], d = corners[(i + 1) % 4];
            rope(rope, last, level, o, c[0], c[1], d[0], d[1], preview, alpha);
        }
        if (preview) return;
        VertexConsumer wood = buffers.getBuffer(RenderType.entityCutoutNoCull(WOOD));
        for (float[] c : corners) {
            int cx = o.getX() + Mth.floor(c[0]), cz = o.getZ() + Mth.floor(c[1]);
            boolean stake = (cx == a.getX() && cz == a.getZ()) || (cx == b.getX() && cz == b.getZ());
            if (!stake) peg(wood, last, LevelRenderer.getLightColor(level, new BlockPos(cx, o.getY(), cz)), c[0], c[1]);
        }
    }

    /** One sagging span of rope from (ax, az) to (bx, bz): two crossed ribbons, so it reads from any side. */
    private static void rope(VertexConsumer vc, PoseStack.Pose pose, Level level, BlockPos o,
                             float ax, float az, float bx, float bz, boolean dashed, int alpha) {
        float dx = bx - ax, dz = bz - az, len = Mth.sqrt(dx * dx + dz * dz);
        if (len < 1.0e-3f) return;
        int n = Math.max(2, Mth.ceil(len * 3));
        float sag = Math.min(0.22f, 0.04f * len);
        float nx = -dz / len, nz = dx / len;              // horizontal, across the span
        float px = nx * ROPE_W, pz = nz * ROPE_W;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = 0; i < n; i++) {
            if (dashed && (i & 1) == 1) continue;
            float t0 = i / (float) n, t1 = (i + 1) / (float) n;
            float sx = ax + dx * t0, sz = az + dz * t0, sy = ROPE_Y - sag * 4 * t0 * (1 - t0);
            float ex = ax + dx * t1, ez = az + dz * t1, ey = ROPE_Y - sag * 4 * t1 * (1 - t1);
            at.set(o.getX() + Mth.floor((sx + ex) / 2), o.getY() + Mth.floor((sy + ey) / 2), o.getZ() + Mth.floor((sz + ez) / 2));
            int light = LevelRenderer.getLightColor(level, at);
            // Upright ribbon.
            v(vc, pose, sx, sy - ROPE_W, sz, 0, 0, alpha, light, nx, 0, nz);
            v(vc, pose, ex, ey - ROPE_W, ez, 0, 1, alpha, light, nx, 0, nz);
            v(vc, pose, ex, ey + ROPE_W, ez, 1, 1, alpha, light, nx, 0, nz);
            v(vc, pose, sx, sy + ROPE_W, sz, 1, 0, alpha, light, nx, 0, nz);
            // Flat ribbon.
            v(vc, pose, sx - px, sy, sz - pz, 0, 0, alpha, light, 0, 1, 0);
            v(vc, pose, ex - px, ey, ez - pz, 0, 1, alpha, light, 0, 1, 0);
            v(vc, pose, ex + px, ey, ez + pz, 1, 1, alpha, light, 0, 1, 0);
            v(vc, pose, sx + px, sy, sz + pz, 1, 0, alpha, light, 0, 1, 0);
        }
    }

    /** A thin wooden peg at a corner without a stake, from the ground to just above the rope. */
    private static void peg(VertexConsumer vc, PoseStack.Pose pose, int light, float cx, float cz) {
        float x0 = cx - PEG_W, x1 = cx + PEG_W, z0 = cz - PEG_W, z1 = cz + PEG_W, top = ROPE_Y + 0.1f;
        float u0 = 0.45f, u1 = 0.55f;
        // Four sides, then the top.
        v(vc, pose, x0, 0, z1, u0, 1, 255, light, 0, 0, 1); v(vc, pose, x1, 0, z1, u1, 1, 255, light, 0, 0, 1);
        v(vc, pose, x1, top, z1, u1, 0, 255, light, 0, 0, 1); v(vc, pose, x0, top, z1, u0, 0, 255, light, 0, 0, 1);
        v(vc, pose, x1, 0, z0, u0, 1, 255, light, 0, 0, -1); v(vc, pose, x0, 0, z0, u1, 1, 255, light, 0, 0, -1);
        v(vc, pose, x0, top, z0, u1, 0, 255, light, 0, 0, -1); v(vc, pose, x1, top, z0, u0, 0, 255, light, 0, 0, -1);
        v(vc, pose, x1, 0, z1, u0, 1, 255, light, 1, 0, 0); v(vc, pose, x1, 0, z0, u1, 1, 255, light, 1, 0, 0);
        v(vc, pose, x1, top, z0, u1, 0, 255, light, 1, 0, 0); v(vc, pose, x1, top, z1, u0, 0, 255, light, 1, 0, 0);
        v(vc, pose, x0, 0, z0, u0, 1, 255, light, -1, 0, 0); v(vc, pose, x0, 0, z1, u1, 1, 255, light, -1, 0, 0);
        v(vc, pose, x0, top, z1, u1, 0, 255, light, -1, 0, 0); v(vc, pose, x0, top, z0, u0, 0, 255, light, -1, 0, 0);
        v(vc, pose, x0, top, z0, u0, u0, 255, light, 0, 1, 0); v(vc, pose, x0, top, z1, u0, u1, 255, light, 0, 1, 0);
        v(vc, pose, x1, top, z1, u1, u1, 255, light, 0, 1, 0); v(vc, pose, x1, top, z0, u1, u0, 255, light, 0, 1, 0);
    }

    private static void v(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, int alpha,
                          int light, float nx, float ny, float nz) {
        vc.addVertex(pose, x, y, z).setColor(255, 255, 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, ny, nz);
    }

    // --- the tally slate --------------------------------------------------------------------------------------

    private void slate(StockpileStakeBlockEntity be, PoseStack pose, MultiBufferSource buffers, int light) {
        AABB vol = be.volume();
        if (vol == null) return;
        BlockPos p = be.getBlockPos();
        // Hang it on the side of the stake facing away from the stockpile, so it reads from outside the cordon.
        double ox = p.getX() + 0.5 - vol.getCenter().x, oz = p.getZ() + 0.5 - vol.getCenter().z;
        float yaw = Math.abs(oz) >= Math.abs(ox) ? (oz >= 0 ? 0 : 180) : (ox >= 0 ? 90 : -90);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(0, 0, 0.13);
        pose.scale(PX, PX, PX);
        PoseStack.Pose last = pose.last();

        rect(buffers.getBuffer(RenderType.entityCutoutNoCull(WOOD)), last, -30, -24, 30, 24, 0, light);
        rect(buffers.getBuffer(RenderType.entityCutoutNoCull(SLATE)), last, -27, -21, 27, 21, 0.5f, light);

        List<StockpileStakeBlockEntity.TallyLine> lines = be.lines();
        VertexConsumer chalk = buffers.getBuffer(RenderType.entityCutoutNoCull(CHALK));
        // How full: a chalk box along the top, filled as far as the stockpile is.
        rect(chalk, last, -24, 17, 24, 18, 1, light);
        rect(chalk, last, -24, 12, 24, 13, 1, light);
        rect(chalk, last, -24, 12, -23, 18, 1, light);
        rect(chalk, last, 23, 12, 24, 18, 1, light);
        if (be.capacity() > 0 && be.used() > 0) {
            float w = 46f * Math.min(1f, be.used() / (float) be.capacity());
            rect(chalk, last, -23, 13, -23 + Math.max(1, w), 17, 1, light);
        }
        for (int i = 0; i < lines.size(); i++) {
            int n = lines.get(i).count();
            if (n <= 20) tally(chalk, last, -13, 9 - i * 10, n, light);
        }
        // Then the pictures and the numbers, each its own render type.
        for (int i = 0; i < lines.size(); i++) {
            StockpileStakeBlockEntity.TallyLine line = lines.get(i);
            float top = 9 - i * 10;
            pose.pushPose();
            pose.translate(-20, top - 4, 2.5f);
            pose.scale(8, 8, 0.4f);
            items.renderStatic(new ItemStack(line.item()), ItemDisplayContext.GUI, light, OverlayTexture.NO_OVERLAY, pose,
                    buffers, be.getLevel(), 0);
            pose.popPose();
            if (line.count() > 20) {
                pose.pushPose();
                pose.translate(-13, top - 0.5f, 1.2f);
                pose.scale(1, -1, 1);
                font.drawInBatch(String.valueOf(line.count()), 0, 0, CHALK_INK, false, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, light);
                pose.popPose();
            }
        }
        if (be.kinds() > lines.size()) {
            pose.pushPose();
            pose.translate(14, -12.5f, 1.2f);
            pose.scale(0.75f, -0.75f, 0.75f);
            font.drawInBatch("+" + (be.kinds() - lines.size()), 0, 0, CHALK_INK, false, pose.last().pose(), buffers,
                    Font.DisplayMode.NORMAL, 0, light);
            pose.popPose();
        }
        pose.popPose();
    }

    /** Chalk tally marks, four strokes and a slash per five, starting at {@code x} with the row's top at {@code top}. */
    private static void tally(VertexConsumer vc, PoseStack.Pose pose, float x, float top, int n, int light) {
        for (int g = 0; g * 5 < n; g++) {
            float gx = x + g * 10;
            int strokes = Math.min(4, n - g * 5);
            for (int k = 0; k < strokes; k++) rect(vc, pose, gx + k * 2, top - 8, gx + k * 2 + 1, top - 1, 1, light);
            if (n - g * 5 >= 5) {
                // The fifth mark slashes across the four.
                quad(vc, pose, gx - 1, top - 7, gx + 8, top - 2.5f, gx + 8, top - 1.5f, gx - 1, top - 6, 1.3f, light);
            }
        }
    }

    private static void rect(VertexConsumer vc, PoseStack.Pose pose, float x0, float y0, float x1, float y1, float z, int light) {
        quad(vc, pose, x0, y0, x1, y0, x1, y1, x0, y1, z, light);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, float ax, float ay, float bx, float by, float cx, float cy,
                             float dx, float dy, float z, int light) {
        float s = 1 / 64f;   // texture: a block texel per ~4 slate units, so grain shows
        v(vc, pose, ax, ay, z, ax * s + 0.5f, 0.5f - ay * s, 255, light, 0, 0, 1);
        v(vc, pose, bx, by, z, bx * s + 0.5f, 0.5f - by * s, 255, light, 0, 0, 1);
        v(vc, pose, cx, cy, z, cx * s + 0.5f, 0.5f - cy * s, 255, light, 0, 0, 1);
        v(vc, pose, dx, dy, z, dx * s + 0.5f, 0.5f - dy * s, 255, light, 0, 0, 1);
    }

    // --- culling ----------------------------------------------------------------------------------------------

    @Override
    public boolean shouldRenderOffScreen(StockpileStakeBlockEntity be) { return true; }

    @Override
    public AABB getRenderBoundingBox(StockpileStakeBlockEntity be) {
        BlockPos p = be.getBlockPos();
        @Nullable BlockPos q = be.partner();
        if (q != null) return new AABB(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1)
                .minmax(new AABB(q.getX(), q.getY(), q.getZ(), q.getX() + 1, q.getY() + 1 + be.height(), q.getZ() + 1)).inflate(0.5);
        return new AABB(p).inflate(StakeMatch.clientMaxSide + 2);
    }
}
