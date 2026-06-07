package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.entities.CorruptedIllager;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;

public abstract class CorruptedIllagerRenderer<T extends CorruptedIllager> extends MobRenderer<T, CorruptedIllagerRenderState, CorruptedIllagerModel> {
    protected CorruptedIllagerRenderer(EntityRendererProvider.Context ctx, CorruptedIllagerModel model, float shadowRadius) {
        super(ctx, model, shadowRadius);
        this.addLayer(new CustomHeadLayer<>(this, ctx.getModelSet(), ctx.getPlayerSkinRenderCache()));
    }

    @Override
    public CorruptedIllagerRenderState createRenderState() {
        return new CorruptedIllagerRenderState();
    }

    @Override
    public void extractRenderState(T illagerEntity, CorruptedIllagerRenderState renderState, float partialTick) {
        super.extractRenderState(illagerEntity, renderState, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(illagerEntity, renderState, this.itemModelResolver, partialTick);
        renderState.state = illagerEntity.getState();
        renderState.modelDamaged = illagerEntity.isModelDamaged();
        renderState.aggressive = illagerEntity.isAggressive();
        renderState.mainArm = illagerEntity.getMainArm();
    }

    @Override
    protected void scale(CorruptedIllagerRenderState renderState, PoseStack matrixStack) {
        matrixStack.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
