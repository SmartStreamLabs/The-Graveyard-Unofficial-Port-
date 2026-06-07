package com.finallion.graveyard.entities.renders.features;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;

public class SkeletonCreeperEyes extends RenderLayer<Creeper, CreeperModel<Creeper>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("graveyard:textures/entity/skeleton_creeper_eyes.png");

    public SkeletonCreeperEyes(RenderLayerParent<Creeper, CreeperModel<Creeper>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Creeper entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        renderColoredCutoutModel(this.getParentModel(), TEXTURE, poseStack, bufferSource, 15728640, entity, 0xFFFFFFFF);
    }
}
