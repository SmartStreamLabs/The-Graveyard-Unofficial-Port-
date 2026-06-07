package com.finallion.graveyard.entities.renders.features;

import com.finallion.graveyard.entities.AcolyteEntity;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class AcolyteEyes extends RenderLayer<AcolyteEntity, CorruptedIllagerModel<AcolyteEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("graveyard:textures/entity/acolyte_eyes.png");

    public AcolyteEyes(RenderLayerParent<AcolyteEntity, CorruptedIllagerModel<AcolyteEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource bufferSource, int packedLight, AcolyteEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, matrices, bufferSource, 15728640, entity, 0xFFFFFFFF);
    }
}
