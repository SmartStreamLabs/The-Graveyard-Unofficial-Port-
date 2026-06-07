package com.finallion.graveyard.entities.renders.features;

import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.entities.renders.CorruptedIllagerRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class VindicatorEyes extends RenderLayer<CorruptedIllagerRenderState, CorruptedIllagerModel> {
    private static final Identifier TEXTURE = Identifier.parse("graveyard:textures/entity/corrupted_vindicator_eyes.png");

    public VindicatorEyes(RenderLayerParent<CorruptedIllagerRenderState, CorruptedIllagerModel> context) {
        super(context);
    }

    @Override
    public void submit(PoseStack matrices, SubmitNodeCollector collector, int packedLight, CorruptedIllagerRenderState renderState, float yRot, float xRot) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, matrices, collector, 15728640, renderState, 0xFFFFFFFF, 0);
    }

}
