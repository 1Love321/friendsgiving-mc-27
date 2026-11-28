package com.cybersicilian.exile_frontier.client;

import com.cybersicilian.exile_frontier.ExileFrontier;
import com.cybersicilian.exile_frontier.resident.ResidentEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Placeholder look: a player-shaped body with a skin per specialist (textures/entity/resident/<name>.png). */
public class ResidentRenderer extends HumanoidMobRenderer<ResidentEntity, HumanoidModel<ResidentEntity>> {
    public ResidentRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ResidentEntity entity) {
        String name = entity.residentId().map(ResourceLocation::getPath).orElse("wayfinder");
        return ExileFrontier.id("textures/entity/resident/" + name + ".png");
    }
}
