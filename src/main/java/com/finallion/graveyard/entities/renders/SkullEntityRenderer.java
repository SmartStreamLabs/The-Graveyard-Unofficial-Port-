package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.entities.projectiles.SkullEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;


public class SkullEntityRenderer extends EntityRenderer<SkullEntity, SkullEntityRenderer.SkullEntityRenderState> {
    private static final Identifier TEXTURE = Identifier.parse("textures/entity/skeleton/skeleton.png");
    private final SkullModel model;

    public SkullEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SkullModel(context.bakeLayer(ModelLayers.SKELETON_SKULL));
    }

    @Override
    protected int getBlockLightLevel(SkullEntity p_114087_, BlockPos p_114088_) {
        return 15;
    }

    @Override
    public SkullEntityRenderState createRenderState() {
        return new SkullEntityRenderState();
    }

    @Override
    public void extractRenderState(SkullEntity skullEntity, SkullEntityRenderState renderState, float partialTick) {
        super.extractRenderState(skullEntity, renderState, partialTick);
        renderState.modelState.yRot = Mth.rotLerp(partialTick, skullEntity.yRotO, skullEntity.getYRot());
        renderState.modelState.xRot = Mth.lerp(partialTick, skullEntity.xRotO, skullEntity.getXRot());
    }

    @Override
    public void submit(SkullEntityRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        matrixStack.pushPose();
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(this.model, renderState.modelState, matrixStack, RenderTypes.entityCutout(this.getTextureLocation(renderState)), renderState.lightCoords, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, null);
        matrixStack.popPose();
        super.submit(renderState, matrixStack, collector, cameraRenderState);
    }

    public Identifier getTextureLocation(SkullEntityRenderState entity) {
        return TEXTURE;
    }

    public static class SkullEntityRenderState extends EntityRenderState {
        public final SkullModelBase.State modelState = new SkullModelBase.State();
    }

}
