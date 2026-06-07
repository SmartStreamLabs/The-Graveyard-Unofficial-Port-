package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.renders.features.SkeletonCreeperEyes;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class SkeletonCreeperRender extends CreeperRenderer {
    private static final ResourceLocation CREEPER_LOCATION = ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/skeleton_creeper.png");

    public SkeletonCreeperRender(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new SkeletonCreeperEyes(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Creeper entity) {
        return CREEPER_LOCATION;
    }
}
