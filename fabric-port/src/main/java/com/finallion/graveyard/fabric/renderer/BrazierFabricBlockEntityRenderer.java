package com.finallion.graveyard.fabric.renderer;

import com.finallion.graveyard.client.render.GraveyardGeoBlockRenderer;
import com.finallion.graveyard.fabric.blockentity.BrazierFabricBlockEntity;
import com.finallion.graveyard.fabric.model.BrazierFabricModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BrazierFabricBlockEntityRenderer extends GraveyardGeoBlockRenderer<BrazierFabricBlockEntity> {
    public BrazierFabricBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new BrazierFabricModel());
    }

    @Override
    public int getViewDistance() {
        return 32;
    }

    @Override
    public RenderType getRenderType(BrazierFabricBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutout(getTextureLocation(animatable));
    }
}
