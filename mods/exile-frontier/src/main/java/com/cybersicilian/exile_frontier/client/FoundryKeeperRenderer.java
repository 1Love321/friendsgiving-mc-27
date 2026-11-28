package com.cybersicilian.exile_frontier.client;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.boss.FoundryKeeperEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Placeholder look: a big humanoid in cast iron with a glowing crucible chest, until the real model lands. */
public class FoundryKeeperRenderer extends HumanoidMobRenderer<FoundryKeeperEntity, HumanoidModel<FoundryKeeperEntity>> {
    private static final ResourceLocation TEXTURE = ExileFrontier.id("textures/entity/foundry_keeper.png");

    public FoundryKeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 1.0F);
    }

    @Override
    protected void scale(FoundryKeeperEntity entity, PoseStack pose, float partialTick) {
        pose.scale(1.65F, 1.65F, 1.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(FoundryKeeperEntity entity) {
        return TEXTURE;
    }
}
