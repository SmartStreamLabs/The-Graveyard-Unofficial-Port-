package com.finallion.graveyard.entities.renders.features;

import com.finallion.graveyard.entities.CorruptedVindicator;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class VindicatorEyes extends RenderLayer<CorruptedVindicator, CorruptedIllagerModel<CorruptedVindicator>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("graveyard:textures/entity/corrupted_vindicator_eyes.png");

    public VindicatorEyes(RenderLayerParent<CorruptedVindicator, CorruptedIllagerModel<CorruptedVindicator>> context) {
        super(context);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource bufferSource, int packedLight, CorruptedVindicator entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, matrices, bufferSource, 15728640, entity, 0xFFFFFFFF);
    }
}
