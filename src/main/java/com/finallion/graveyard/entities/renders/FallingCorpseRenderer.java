package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.client.render.GraveyardGeoEntityRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;

import com.finallion.graveyard.entities.FallingCorpse;
import com.finallion.graveyard.entities.models.FallingCorpseModel;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.geckolib.renderer.base.RenderPassInfo;

public class FallingCorpseRenderer extends GraveyardGeoEntityRenderer<FallingCorpse> {

    public FallingCorpseRenderer(EntityRendererProvider.Context context) {
        super(context, new FallingCorpseModel());
        this.shadowRadius = 0.4F;
    }

    @Override
    protected void applyRotations(RenderPassInfo<GraveyardGeoRenderStates.Entity> renderPassInfo, PoseStack matrixStackIn, float nativeScale) {
        super.applyRotations(renderPassInfo, matrixStackIn, nativeScale);
        FallingCorpse entityLiving = GraveyardGeoRenderStates.getAnimatable(renderPassInfo.renderState(), FallingCorpse.class);
        if (entityLiving != null) {
            matrixStackIn.mulPose(Axis.YP.rotationDegrees(entityLiving.getRotation()));
        }
    }


    @Override
    public RenderType getRenderType(GraveyardGeoRenderStates.Entity renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

}
