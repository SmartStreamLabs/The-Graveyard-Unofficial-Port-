package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.TheGraveyardClient;
import com.finallion.graveyard.entities.AcolyteEntity;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.entities.renders.features.AcolyteEyes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class AcolyteRender extends CorruptedIllagerRenderer<AcolyteEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID,"textures/entity/acolyte.png");

    public AcolyteRender(EntityRendererProvider.Context context) {
        super(context, new CorruptedIllagerModel(context.bakeLayer(TheGraveyardClient.CORRUPTED_ILLAGER_MODEL_LAYER)), 0.5F);
        this.model.getHat().visible = true;
        this.addLayer(new AcolyteEyes(this));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, AcolyteEntity acolyte, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (acolyte.isAggressive()) {
                    super.render(poseStack, bufferSource, packedLight, acolyte, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(AcolyteEntity entity) {
        return TEXTURE;
    }

}
