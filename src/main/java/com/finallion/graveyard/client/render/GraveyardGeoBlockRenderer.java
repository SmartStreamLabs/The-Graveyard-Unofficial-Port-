package com.finallion.graveyard.client.render;

import net.minecraft.world.level.block.entity.BlockEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class GraveyardGeoBlockRenderer<T extends BlockEntity & GeoAnimatable> extends GeoBlockRenderer<T, GraveyardGeoRenderStates.Block> {
    public GraveyardGeoBlockRenderer(BlockEntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    @Override
    public GraveyardGeoRenderStates.Block createRenderState() {
        return new GraveyardGeoRenderStates.Block();
    }

    @Override
    public void captureDefaultRenderState(T animatable, Void relatedObject, GraveyardGeoRenderStates.Block renderState, float partialTick) {
        super.captureDefaultRenderState(animatable, relatedObject, renderState, partialTick);
        renderState.setAnimatable(animatable);
    }
}
