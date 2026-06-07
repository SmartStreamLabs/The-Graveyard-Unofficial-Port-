package com.finallion.graveyard.entities.renders.features;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;

public class SkeletonCreeperEyes extends RenderLayer<CreeperRenderState, CreeperModel> {
    private static final Identifier TEXTURE = Identifier.parse("graveyard:textures/entity/skeleton_creeper_eyes.png");

    public SkeletonCreeperEyes(RenderLayerParent<CreeperRenderState, CreeperModel> p_117346_) {
        super(p_117346_);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CreeperRenderState renderState, float yRot, float xRot) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, poseStack, collector, 15728640, renderState, 0xFFFFFFFF, 0);
    }

}
