package com.finallion.graveyard.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;

public class GraveyardGeoEntityRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T, GraveyardGeoRenderStates.Entity> {
    public GraveyardGeoEntityRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
    }

    @Override
    public GraveyardGeoRenderStates.Entity createRenderState(T animatable, Void relatedObject) {
        GraveyardGeoRenderStates.Entity renderState = new GraveyardGeoRenderStates.Entity();
        renderState.setAnimatable(animatable);
        return renderState;
    }
}
