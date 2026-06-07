package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.client.render.GraveyardGeoEntityRenderer;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;

import com.finallion.graveyard.entities.GhoulingEntity;
import com.finallion.graveyard.entities.models.GhoulingModel;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;

public class GhoulingRenderer extends GraveyardGeoEntityRenderer<GhoulingEntity> {

    public GhoulingRenderer(EntityRendererProvider.Context context) {
        super(context, new GhoulingModel());
        this.shadowRadius = 0.6F;
    }

    @Override
    public RenderType getRenderType(GraveyardGeoRenderStates.Entity renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    // stops the vanilla death animation
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0.0F;
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GraveyardGeoRenderStates.Entity> renderPassInfo, BoneSnapshots boneSnapshots) {
        super.adjustModelBonesForRender(renderPassInfo, boneSnapshots);
        GhoulingEntity ghouling = GraveyardGeoRenderStates.getAnimatable(renderPassInfo.renderState(), GhoulingEntity.class);
        if (ghouling != null) {
            boneSnapshots.ifPresent("chain", snapshot -> snapshot.skipRender(!ghouling.hasCoffin()));
        }
    }

    @Override
    public void preRenderPass(RenderPassInfo<GraveyardGeoRenderStates.Entity> renderPassInfo, SubmitNodeCollector nodeCollector) {
        super.preRenderPass(renderPassInfo, nodeCollector);
        GhoulingEntity ghouling = GraveyardGeoRenderStates.getAnimatable(renderPassInfo.renderState(), GhoulingEntity.class);
        if (ghouling == null || !ghouling.hasCoffin()) {
            return;
        }

        renderPassInfo.model().getBone("torso").ifPresent(bone -> renderPassInfo.addPerBoneRender(bone, (info, torso, collector) -> {
            ItemStackRenderState itemState = new ItemStackRenderState();
            this.itemModelResolver.updateForLiving(itemState, ghouling.getItemBySlot(EquipmentSlot.OFFHAND), ItemDisplayContext.THIRD_PERSON_LEFT_HAND, ghouling);

            info.poseStack().pushPose();
            info.poseStack().mulPose(Axis.XP.rotationDegrees(90));
            info.poseStack().mulPose(Axis.YP.rotationDegrees(90));
            info.poseStack().mulPose(Axis.ZP.rotationDegrees(-25));
            info.poseStack().translate(1.3D, 0.86D, 0.0D);
            info.poseStack().scale(2.0F, 2.0F, 2.0F);
            itemState.submit(info.poseStack(), collector, info.packedLight(), info.packedOverlay(), info.renderColor());
            info.poseStack().popPose();
        }));
    }

}
