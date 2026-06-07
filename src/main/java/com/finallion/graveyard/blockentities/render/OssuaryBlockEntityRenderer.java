package com.finallion.graveyard.blockentities.render;

import com.finallion.graveyard.client.render.GraveyardGeoBlockRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;

import com.finallion.graveyard.blockentities.OssuaryBlockEntity;
import com.finallion.graveyard.blockentities.models.OssuaryModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class OssuaryBlockEntityRenderer extends GraveyardGeoBlockRenderer<OssuaryBlockEntity> {

    public OssuaryBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new OssuaryModel());
    }

    @Override
    public RenderType getRenderType(GraveyardGeoRenderStates.Block renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }


}
