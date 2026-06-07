package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.renders.features.SkeletonCreeperEyes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;


public class SkeletonCreeperRender extends CreeperRenderer {
    private static final Identifier CREEPER_LOCATION = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID,"textures/entity/skeleton_creeper.png");

    public SkeletonCreeperRender(EntityRendererProvider.Context p_174304_) {
        super(p_174304_);
        this.addLayer(new SkeletonCreeperEyes(this));
    }

    @Override
    public Identifier getTextureLocation(CreeperRenderState renderState) {
        return CREEPER_LOCATION;
    }


}
