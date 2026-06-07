package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.client.render.GraveyardGeoEntityRenderer;
import com.finallion.graveyard.entities.NamelessHangedEntity;
import com.finallion.graveyard.entities.models.NamelessHangedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;

public class NamelessHangedRenderer extends GraveyardGeoEntityRenderer<NamelessHangedEntity> {

    public NamelessHangedRenderer(EntityRendererProvider.Context context) {
        super(context, new NamelessHangedModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public RenderType getRenderType(NamelessHangedEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
}
