package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.client.render.GraveyardGeoEntityRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;


import com.finallion.graveyard.entities.GhoulEntity;
import com.finallion.graveyard.entities.models.BaseGhoulModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.geckolib.renderer.base.GeoRenderState;


public class GhoulRenderer extends GraveyardGeoEntityRenderer<GhoulEntity> {

    public GhoulRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BaseGhoulModel());
        this.shadowRadius = 0.7F;
    }

    // stops the vanilla death animation
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0.0F;
    }

}
