package com.cybersicilian.exile_frontier.client;

import com.cybersicilian.exile_frontier.boss.TollingRingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Placeholder look until the boss art lands: the Tolling Ring is a spinning circle of bell items (eight, then four
 * once its bells break off), and each loose bell is one bobbing bell.
 */
public class BellRingRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ItemStack BELL = new ItemStack(Items.BELL);
    private final ItemRenderer items;
    private final boolean ring;

    private BellRingRenderer(EntityRendererProvider.Context context, boolean ring) {
        super(context);
        this.items = context.getItemRenderer();
        this.ring = ring;
        this.shadowRadius = ring ? 1.2F : 0.3F;
    }

    public static <T extends Entity> BellRingRenderer<T> ring(EntityRendererProvider.Context context) {
        return new BellRingRenderer<>(context, true);
    }

    public static <T extends Entity> BellRingRenderer<T> single(EntityRendererProvider.Context context) {
        return new BellRingRenderer<>(context, false);
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float time = entity.tickCount + partialTick;
        pose.pushPose();
        if (ring) {
            int count = entity instanceof TollingRingEntity boss && boss.phase() == 2 ? 4 : 8;
            pose.translate(0.0, 0.75, 0.0);
            pose.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
            for (int i = 0; i < count; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(360.0F / count * i));
                pose.translate(2.2, Mth.sin(time * 0.1F + i) * 0.15, 0.0);
                pose.scale(1.6F, 1.6F, 1.6F);
                items.renderStatic(BELL, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers,
                        entity.level(), entity.getId() + i);
                pose.popPose();
            }
        } else {
            pose.translate(0.0, 0.45 + Mth.sin(time * 0.2F) * 0.1, 0.0);
            pose.mulPose(Axis.YP.rotationDegrees(time * 6.0F));
            items.renderStatic(BELL, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers,
                    entity.level(), entity.getId());
        }
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
