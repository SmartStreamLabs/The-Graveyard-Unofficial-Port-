package com.finallion.graveyard.entities.renders.features;

import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.entities.renders.CorruptedIllagerRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class AcolyteEyes extends RenderLayer<CorruptedIllagerRenderState, CorruptedIllagerModel> {
    private static final Identifier TEXTURE = Identifier.parse("graveyard:textures/entity/acolyte_eyes.png");

    public AcolyteEyes(RenderLayerParent<CorruptedIllagerRenderState, CorruptedIllagerModel> p_117346_) {
        super(p_117346_);
    }

    @Override
    public void submit(PoseStack matrices, SubmitNodeCollector collector, int packedLight, CorruptedIllagerRenderState renderState, float yRot, float xRot) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, matrices, collector, 15728640, renderState, 0xFFFFFFFF, 0);
    }
}
