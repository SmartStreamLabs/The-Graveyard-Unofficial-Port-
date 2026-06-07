package com.finallion.graveyard.fabric.renderer;

import com.finallion.graveyard.client.render.GraveyardGeoBlockRenderer;
import com.finallion.graveyard.fabric.blockentity.OssuaryFabricBlockEntity;
import com.finallion.graveyard.fabric.model.OssuaryFabricModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class OssuaryFabricBlockEntityRenderer extends GraveyardGeoBlockRenderer<OssuaryFabricBlockEntity> {
    public OssuaryFabricBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new OssuaryFabricModel());
    }

    @Override
    public RenderType getRenderType(OssuaryFabricBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutout(getTextureLocation(animatable));
    }
}
