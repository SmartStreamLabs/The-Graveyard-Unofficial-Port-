package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.client.render.GraveyardGeoEntityRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;

import com.finallion.graveyard.entities.WraithEntity;
import com.finallion.graveyard.entities.models.WraithModel;
import com.finallion.graveyard.entities.renders.features.WraithEyesFeatureRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class WraithRenderer extends GraveyardGeoEntityRenderer<WraithEntity> {

    public WraithRenderer(EntityRendererProvider.Context context) {
        super(context, new WraithModel());
        this.withRenderLayer(new WraithEyesFeatureRenderer(this));
        this.shadowRadius = 0.3F;
    }

    // stops the vanilla death animation
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0.0F;
    }

    @Override
    public RenderType getRenderType(GraveyardGeoRenderStates.Entity renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}



