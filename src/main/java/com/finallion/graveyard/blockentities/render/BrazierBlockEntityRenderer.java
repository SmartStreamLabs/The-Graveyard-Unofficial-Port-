package com.finallion.graveyard.blockentities.render;

import com.finallion.graveyard.client.render.GraveyardGeoBlockRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;

import com.finallion.graveyard.blockentities.BrazierBlockEntity;
import com.finallion.graveyard.blockentities.models.BrazierModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class BrazierBlockEntityRenderer extends GraveyardGeoBlockRenderer<BrazierBlockEntity> {

    public BrazierBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new BrazierModel());
    }

    @Override
    public int getViewDistance() {
        return 32;
    }

    @Override
    public RenderType getRenderType(GraveyardGeoRenderStates.Block renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}
